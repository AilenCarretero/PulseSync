/**
 * Cliente HTTP central de la app.
 *
 * Es un wrapper liviano sobre `fetch` que:
 *  - Resuelve la URL contra `API_URL` y serializa los parámetros de query.
 *  - Adjunta el access token JWT en cada request (si existe).
 *  - Serializa el body como JSON automáticamente (o como FormData en uploads).
 *  - Centraliza el manejo de errores: parsea la respuesta del backend y
 *    siempre lanza una `ApiError` con código + mensaje + errores de validación.
 *  - Refresca tokens de forma transparente: ante un 401 intenta renovar con
 *    el refresh token UNA sola vez; si falla, limpia la sesión y dispara el
 *    evento `auth:logout` que escucha el AuthProvider para redirigir al login.
 *  - Evita refresh concurrentes: si ya hay uno en curso, se reutiliza la
 *    misma promesa.
 *
 * Se exporta como `http` con los verbos habituales (`get`, `post`, `put`,
 * `patch`, `del`, `upload`, `download`).
 */
import { API_URL } from "@/shared/config";
import { ApiError, type BackendError } from "./error";
import { clearAuthTokens, getAccessToken, getRefreshToken, setAuthTokens } from "./tokens";

type Query = Record<string, string | number | boolean | undefined | null>;

// Evita disparar varios refresh en paralelo: si ya hay uno en curso, se reutiliza.
let refreshing: Promise<boolean> | null = null;

function tryRefresh(): Promise<boolean> {
  if (!getRefreshToken()) return Promise.resolve(false);
  if (!refreshing) {
    refreshing = doRefresh().finally(() => {
      refreshing = null;
    });
  }
  return refreshing;
}

async function doRefresh(): Promise<boolean> {
  const refreshToken = getRefreshToken();
  if (!refreshToken) return false;
  try {
    const response = await fetch(buildUrl("/auth/refresh"), {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ refreshToken }),
    });
    if (!response.ok) return false;
    const data = (await response.json()) as {
      accessToken: string;
      refreshToken: string;
    };
    setAuthTokens(data.accessToken, data.refreshToken);
    return true;
  } catch {
    return false;
  }
}

function buildUrl(path: string, query?: Query): string {
  const url = new URL(API_URL + path);
  if (query) {
    for (const [key, value] of Object.entries(query)) {
      if (value !== undefined && value !== null) {
        url.searchParams.set(key, String(value));
      }
    }
  }
  return url.toString();
}

interface RequestOptions {
  body?: unknown;
  query?: Query;
  // Si es FormData, el browser arma el Content-Type con boundary y no se serializa.
  multipart?: boolean;
}

async function request<T>(
  method: string,
  path: string,
  options: RequestOptions = {},
  retried = false,
): Promise<T> {
  const headers: Record<string, string> = {};
  const isMultipart = options.multipart === true;
  if (options.body !== undefined && !isMultipart) headers["Content-Type"] = "application/json";
  const access = getAccessToken();
  if (access) headers["Authorization"] = `Bearer ${access}`;

  let response: Response;
  try {
    response = await fetch(buildUrl(path, options.query), {
      method,
      headers: Object.keys(headers).length ? headers : undefined,
      body:
        options.body === undefined
          ? undefined
          : isMultipart
            ? (options.body as BodyInit)
            : JSON.stringify(options.body),
    });
  } catch {
    throw new ApiError(
      0,
      "No se pudo conectar con el servidor. Verificá que el backend esté corriendo en " + API_URL,
    );
  }

  // 401: el access token venció o es inválido. Intentamos refrescar una sola vez
  // (salvo en los propios endpoints de /auth, que manejan su error directamente).
  if (response.status === 401 && !retried && getRefreshToken() && !path.startsWith("/auth/")) {
    const renovado = await tryRefresh();
    if (renovado) {
      return request<T>(method, path, options, true);
    }
    // No se pudo renovar: cerramos sesión y avisamos a la app para que redirija al login.
    clearAuthTokens();
    window.dispatchEvent(new CustomEvent("auth:logout"));
  }

  // 204 No Content (típico en DELETE) — no hay cuerpo que parsear.
  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  const data = text ? safeParse(text) : undefined;

  if (!response.ok) {
    const err = (data ?? {}) as BackendError;
    throw new ApiError(
      response.status,
      err.mensaje || err.error || `Error ${response.status}`,
      err.erroresValidacion,
    );
  }

  return data as T;
}

// =====================================================================
//  Descarga de archivos binarios (PDFs de estudios).
//  Devuelve directamente el Blob para que el caller decida qué hacer
//  (abrirlo en pestaña nueva, dispararlo como descarga, etc.).
//  Aplica el mismo flujo de refresh-token que `request()`.
// =====================================================================
async function downloadBlob(path: string, retried = false): Promise<Blob> {
  const headers: Record<string, string> = {};
  const access = getAccessToken();
  if (access) headers["Authorization"] = `Bearer ${access}`;

  let response: Response;
  try {
    response = await fetch(buildUrl(path), { method: "GET", headers });
  } catch {
    throw new ApiError(0, "No se pudo conectar con el servidor.");
  }

  if (response.status === 401 && !retried && getRefreshToken() && !path.startsWith("/auth/")) {
    const renovado = await tryRefresh();
    if (renovado) return downloadBlob(path, true);
    clearAuthTokens();
    window.dispatchEvent(new CustomEvent("auth:logout"));
  }

  if (!response.ok) {
    // El backend devuelve JSON con el error incluso en endpoints binarios.
    const text = await response.text();
    const err = (text ? safeParse(text) : {}) as BackendError;
    throw new ApiError(
      response.status,
      err.mensaje || err.error || `Error ${response.status}`,
      err.erroresValidacion,
    );
  }

  return response.blob();
}

function safeParse(text: string): unknown {
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

export const http = {
  get: <T>(path: string, query?: Query) => request<T>("GET", path, { query }),
  post: <T>(path: string, body?: unknown) => request<T>("POST", path, { body }),
  put: <T>(path: string, body?: unknown) => request<T>("PUT", path, { body }),
  patch: <T>(path: string, body?: unknown) => request<T>("PATCH", path, { body }),
  del: <T>(path: string) => request<T>("DELETE", path),
  // Sube un archivo (multipart/form-data). El backend espera la parte `archivo`.
  upload: <T>(path: string, file: File, fieldName = "archivo") => {
    const fd = new FormData();
    fd.append(fieldName, file);
    return request<T>("POST", path, { body: fd, multipart: true });
  },
  // Descarga binarios (PDFs de estudios). Devuelve Blob.
  download: (path: string) => downloadBlob(path),
};
