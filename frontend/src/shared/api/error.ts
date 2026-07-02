/**
 * Modelo de errores compartido entre frontend y backend.
 *
 * El backend (GlobalExceptionHandler de Spring) responde con un cuerpo JSON
 * uniforme ante cualquier excepción. Acá reflejamos ese contrato y exponemos
 * una clase de error tipada (`ApiError`) que es la que lanzan todas las
 * llamadas HTTP del frontend, lo que permite hacer `instanceof ApiError`
 * en los componentes y mostrar mensajes coherentes al usuario.
 */

// Estructura de error uniforme que devuelve el backend (GlobalExceptionHandler).
interface BackendError {
  timestamp?: string;
  status?: number;
  error?: string;
  mensaje?: string;
  erroresValidacion?: Record<string, string>;
}

/**
 * Error tipado que lanzan todas las llamadas a la API.
 *
 * Incluye el código HTTP, un mensaje legible y, opcionalmente, un mapa de
 * errores de validación por campo (clave = nombre del campo en el DTO).
 */
export class ApiError extends Error {
  status: number;
  erroresValidacion?: Record<string, string>;

  constructor(status: number, mensaje: string, erroresValidacion?: Record<string, string>) {
    super(mensaje);
    this.name = "ApiError";
    this.status = status;
    this.erroresValidacion = erroresValidacion;
  }
}

export type { BackendError };
