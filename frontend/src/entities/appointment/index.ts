/** Barrel público de la entidad Turno: API, tipos y etiquetas. */
export { turnosApi } from "./api/turno.api";
export type {
  Turno,
  EstadoTurno,
  TipoTurno,
  TurnosPorDia,
  TurnosPorEspecialidad,
  PicoHorario,
} from "./model/types";
export {
  estadoTurnoLabel,
  estadoTurnoBadge,
  tipoTurnoLabel,
  ESTADOS_TURNO,
  TIPOS_TURNO,
} from "./lib/labels";
