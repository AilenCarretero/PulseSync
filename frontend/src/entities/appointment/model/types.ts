/**
 * Tipos del dominio Turno (citas médicas).
 *
 * Incluye el modelo principal, sus enums (estado y tipo) y las vistas
 * agregadas que devuelve el backend para alimentar los KPIs y gráficos
 * del dashboard del administrador.
 */

import type { TipoEstudio } from "@/entities/study";

export type EstadoTurno =
  | "DISPONIBLE"
  | "PENDIENTE"
  | "CONFIRMADO"
  | "CANCELADO"
  | "FINALIZADO"
  | "AUSENTE";

export type TipoTurno = "CONSULTA" | "CONTROL" | "ESTUDIO";

export interface Turno {
  id?: number;
  descripcion?: string | null;
  fecha: string;
  hora: string;
  estadoTurno?: EstadoTurno | null;
  tipoTurno: TipoTurno;
  tipoEstudio?: TipoEstudio | null;
  duracionTurno?: number | null;
  pacienteId?: number | null;
  medicoId?: number | null;
  centroMedicoId?: number | null;
  pagoId?: number | null;
}

// KPIs del dashboard admin.
export interface TurnosPorDia {
  fecha: string; // yyyy-MM-dd
  cantidad: number;
}
export interface TurnosPorEspecialidad {
  especializacion: string;
  cantidad: number;
}
export interface PicoHorario {
  hora: number; // 0..23
  cantidad: number;
}
