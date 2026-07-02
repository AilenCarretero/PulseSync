import type { Genero } from "@/shared/api";

/**
 * Modelo de Médico del backend. Datos personales + matrícula y
 * especialización, además del usuario de acceso y la dirección.
 */
export interface Medico {
  id?: number;
  nombre: string;
  apellido: string;
  telefono?: string | null;
  dni: string;
  fechaNacimiento?: string | null;
  genero: Genero;
  usuarioId?: number | null;
  direccionId?: number | null;
  matricula: string;
  especializacion: string;
}

/**
 * Vista de "profesional más demandado" devuelta por el dashboard del admin:
 * agrega la cantidad de turnos asignados a cada médico en un período.
 */
export interface ProfesionalDemandado {
  medicoId: number;
  nombre: string;
  apellido: string;
  especializacion: string;
  cantidadTurnos: number;
}
