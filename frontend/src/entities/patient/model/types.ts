import type { Genero } from "@/shared/api";

/**
 * Modelo de Paciente del backend.
 *
 * Combina los datos personales con los datos clínicos básicos (alergias,
 * medicación, peso, altura) y referencias a las entidades relacionadas
 * (usuario de acceso, dirección y la historia clínica del paciente).
 */
export interface Paciente {
  id?: number;
  nombre: string;
  apellido: string;
  telefono?: string | null;
  dni: string;
  fechaNacimiento?: string | null;
  genero: Genero;
  usuarioId?: number | null;
  direccionId?: number | null;
  alergias?: string | null;
  medicacion?: string | null;
  peso?: number | null;
  altura?: number | null;
  historiaClinicaId?: number | null;
}
