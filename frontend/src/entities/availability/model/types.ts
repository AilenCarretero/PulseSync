/**
 * Tipos del dominio Disponibilidad médica.
 *
 * `Disponibilidad` representa una franja horaria recurrente por día de
 * semana en la que el médico atiende (con la duración de cada turno).
 * `SlotDisponible` es el hueco libre concreto que devuelve el backend
 * tras descontar los turnos ya reservados.
 */
export type DiaSemana = "LUNES" | "MARTES" | "MIERCOLES" | "JUEVES" | "VIERNES";

export interface Disponibilidad {
  id?: number;
  diaSemana: DiaSemana;
  horaInicio: string;
  horaFin: string;
  duracionTurno: number;
  activo?: boolean;
}

// Hueco libre devuelto por GET /disponibilidades/medico/{id}/slots.
export interface SlotDisponible {
  fecha: string; // yyyy-MM-dd
  hora: string; // HH:mm:ss
  duracionMinutos: number;
}
