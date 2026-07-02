/**
 * Etiquetas legibles de los días de semana del enum del backend y
 * listado ordenado para alimentar selects y chips.
 */
import type { DiaSemana } from "../model/types";

export const diaSemanaLabel: Record<DiaSemana, string> = {
  LUNES: "Lunes",
  MARTES: "Martes",
  MIERCOLES: "Miércoles",
  JUEVES: "Jueves",
  VIERNES: "Viernes",
};

export const DIAS_SEMANA: DiaSemana[] = [
  "LUNES",
  "MARTES",
  "MIERCOLES",
  "JUEVES",
  "VIERNES",
];
