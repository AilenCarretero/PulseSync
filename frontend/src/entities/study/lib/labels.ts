/**
 * Etiquetas legibles para los tipos de estudio + listado ordenado para
 * alimentar selects en los formularios de carga de estudios.
 */
import type { TipoEstudio } from "../model/types";

export const tipoEstudioLabel: Record<TipoEstudio, string> = {
  ELECTROCARDIOGRAMA: "Electrocardiograma",
  ECODOPPLER: "Ecodoppler",
  ERGOMETRIA: "Ergometría",
  RADIOTORAX: "Radiografía de tórax",
  ANALISIS: "Análisis de laboratorio",
  RMCARDIACA: "Resonancia cardíaca",
  TCCARDIACA: "Tomografía cardíaca",
  HOLTER: "Holter",
  MAPA: "MAPA (presión 24hs)",
};

export const TIPOS_ESTUDIO: TipoEstudio[] = [
  "ELECTROCARDIOGRAMA",
  "ECODOPPLER",
  "ERGOMETRIA",
  "RADIOTORAX",
  "ANALISIS",
  "RMCARDIACA",
  "TCCARDIACA",
  "HOLTER",
  "MAPA",
];
