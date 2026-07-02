/**
 * Tipos del dominio Usuario.
 *
 * Un Usuario representa la cuenta de acceso al sistema (email + password)
 * y su rol determina qué portal y qué acciones tiene disponibles.
 * Refleja el modelo de Spring Security del backend.
 */

export type Rol = "ADMIN" | "MEDICO" | "PACIENTE";

export interface Usuario {
  id?: number;
  email: string;
  password?: string;
  rol: Rol;
}
