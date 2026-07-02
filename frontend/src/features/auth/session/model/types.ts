import type { Genero } from "@/shared/api";
import type { Rol } from "@/entities/user";

/**
 * Tipos compartidos por toda la feature de sesión.
 *
 *  - `LoginResponse` es lo que devuelve el backend al loguearse o registrarse:
 *    los datos del usuario + el par de tokens JWT (access y refresh).
 *  - `TokenResponse` es la respuesta del endpoint de refresh, con un par
 *    de tokens nuevos.
 *  - `RegisterRequest` modela los datos que envía el formulario público
 *    de alta de paciente (POST /auth/register).
 */
export interface LoginResponse {
  usuarioId: number;
  email: string;
  rol: Rol;
  nombre?: string | null;
  apellido?: string | null;
  pacienteId?: number | null;
  medicoId?: number | null;
  // Tokens JWT que devuelve el backend al iniciar sesión / registrarse.
  accessToken?: string;
  refreshToken?: string;
  tokenType?: string;
}

// Respuesta del endpoint /auth/refresh.
export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
}

// Datos del alta pública de paciente (POST /auth/register).
export interface RegisterRequest {
  nombre: string;
  apellido: string;
  dni: string;
  genero: Genero;
  fechaNacimiento?: string | null;
  telefono?: string | null;
  email: string;
  password: string;
}
