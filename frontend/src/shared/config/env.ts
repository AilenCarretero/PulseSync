/**
 * URL base del backend.
 *
 * Por defecto apunta al backend local (`http://localhost:8080/api/v1`) pero
 * se puede sobreescribir definiendo `VITE_API_URL` en el archivo `.env`.
 * Se le quita la barra final para concatenar paths de forma consistente.
 */
export const API_URL =
  import.meta.env.VITE_API_URL?.replace(/\/$/, "") ?? "http://localhost:8080/api/v1";

/**
 * URL del WebSocket (STOMP) del backend. Se deriva de `API_URL`: cambia el
 * esquema http(s)→ws(s) y reemplaza el sufijo `/api/v1` por `/ws`.
 * Ej: http://localhost:8080/api/v1 → ws://localhost:8080/ws
 */
export const WS_URL = API_URL.replace(/^http/, "ws").replace(/\/api\/v1$/, "") + "/ws";
