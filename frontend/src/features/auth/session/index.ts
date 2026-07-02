/**
 * Barrel público de la feature `auth/session`. Expone el provider, el
 * hook `useAuth`, el helper de redirección por rol, el cliente de la API
 * de autenticación y los tipos que se comparten con otras features.
 */
export { AuthProvider, useAuth } from "./model/AuthContext";
export { homePathForRol } from "./model/home-path";
export { authApi } from "./api/auth.api";
export type {
  LoginResponse,
  TokenResponse,
  RegisterRequest,
} from "./model/types";
