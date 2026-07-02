/**
 * Manejo de tokens JWT (access + refresh).
 *
 * El frontend es la fuente de verdad de los tokens: los persiste en
 * `localStorage` para sobrevivir a recargas y los expone a través de
 * getters que consume el cliente HTTP. El cliente (ver `http.ts`) los
 * adjunta en cada request como `Authorization: Bearer ...` y, ante un 401,
 * intenta renovarlos automáticamente con el refresh token.
 */

const ACCESS_KEY = "pulsesync.accessToken";
const REFRESH_KEY = "pulsesync.refreshToken";

let accessToken: string | null = localStorage.getItem(ACCESS_KEY);
let refreshToken: string | null = localStorage.getItem(REFRESH_KEY);

export function setAuthTokens(access: string, refresh: string): void {
  accessToken = access;
  refreshToken = refresh;
  localStorage.setItem(ACCESS_KEY, access);
  localStorage.setItem(REFRESH_KEY, refresh);
}

export function clearAuthTokens(): void {
  accessToken = null;
  refreshToken = null;
  localStorage.removeItem(ACCESS_KEY);
  localStorage.removeItem(REFRESH_KEY);
}

export function getAccessToken(): string | null {
  return accessToken;
}

export function getRefreshToken(): string | null {
  return refreshToken;
}
