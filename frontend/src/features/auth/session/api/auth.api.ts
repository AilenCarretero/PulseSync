import { http } from "@/shared/api";
import type { LoginResponse, RegisterRequest, TokenResponse } from "../model/types";

/**
 * Cliente del endpoint `/auth`.
 *
 * Concentra todas las operaciones relacionadas con la sesión del usuario:
 * login, alta pública de paciente, refresh de tokens, datos del usuario
 * autenticado y el flujo de "olvidé mi contraseña" (solicitud del link
 * por email + reseteo con el token recibido).
 */
export const authApi = {
  login: (email: string, password: string) =>
    http.post<LoginResponse>("/auth/login", { email, password }),
  // Alta pública de paciente (crea usuario + paciente + historia y devuelve tokens).
  register: (datos: RegisterRequest) => http.post<LoginResponse>("/auth/register", datos),
  // Renueva el par de tokens a partir de un refresh token vigente.
  refresh: (refreshToken: string) =>
    http.post<TokenResponse>("/auth/refresh", { refreshToken }),
  // Datos del usuario autenticado (sirve para restaurar/validar la sesión).
  me: () => http.get<LoginResponse>("/auth/me"),
  // Solicita el envío del enlace para restablecer la contraseña. El backend
  // responde 204 siempre (no revela si el email existe).
  solicitarRestablecimiento: (email: string) =>
    http.post<void>("/auth/forgot-password", { email }),
  // Restablece la contraseña usando el token recibido por email.
  restablecerPassword: (token: string, password: string) =>
    http.post<void>("/auth/reset-password", { token, password }),
};
