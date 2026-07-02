/**
 * Barrel del módulo `shared/api`.
 *
 * Centraliza las exportaciones de la capa HTTP transversal (cliente fetch
 * tipado, error uniforme, gestión de tokens y tipos cross-entidad) para que
 * el resto del código consuma todo desde `@/shared/api`.
 */
export { http } from "./http";
export { ApiError } from "./error";
export {
  setAuthTokens,
  clearAuthTokens,
  getAccessToken,
  getRefreshToken,
} from "./tokens";
export type { Genero } from "./types/genero";
