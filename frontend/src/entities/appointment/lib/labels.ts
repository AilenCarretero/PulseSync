/**
 * Etiquetas, badges y listados ordenados para los enums de Turno.
 *
 * Centraliza la presentación de los estados/tipos de turno (texto visible
 * y clase CSS asociada al badge) para que todas las pantallas muestren la
 * misma información de forma consistente.
 */
import type { EstadoTurno, TipoTurno } from "../model/types";

export const estadoTurnoLabel: Record<EstadoTurno, string> = {
  DISPONIBLE: "Disponible",
  PENDIENTE: "Pendiente",
  CONFIRMADO: "Confirmado",
  CANCELADO: "Cancelado",
  FINALIZADO: "Finalizado",
  AUSENTE: "Ausente",
};

// Clase CSS (badge) asociada a cada estado de turno.
export const estadoTurnoBadge: Record<EstadoTurno, string> = {
  DISPONIBLE: "badge-info",
  PENDIENTE: "badge-warning",
  CONFIRMADO: "badge-success",
  CANCELADO: "badge-danger",
  FINALIZADO: "badge-success",
  AUSENTE: "badge-muted",
};

export const tipoTurnoLabel: Record<TipoTurno, string> = {
  CONSULTA: "Consulta",
  CONTROL: "Control",
  ESTUDIO: "Estudio",
};

export const ESTADOS_TURNO: EstadoTurno[] = [
  "DISPONIBLE",
  "PENDIENTE",
  "CONFIRMADO",
  "CANCELADO",
  "FINALIZADO",
  "AUSENTE",
];
// CONTROL fue fusionado con CONSULTA; se mantiene en el tipo/label para
// mostrar correctamente registros existentes, pero no se ofrece al crear.
export const TIPOS_TURNO: TipoTurno[] = ["CONSULTA", "ESTUDIO"];
