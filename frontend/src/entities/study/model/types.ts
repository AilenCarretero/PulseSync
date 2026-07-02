/**
 * Tipos del dominio Estudio (prácticas diagnósticas cardiológicas).
 *
 * El enum `TipoEstudio` enumera las prácticas que el centro realiza
 * (ECG, ecodoppler, ergometría, etc.). El `Estudio` se vincula a una
 * historia clínica y opcionalmente referencia el turno desde el que se
 * generó y el informe médico asociado.
 */
export type TipoEstudio =
  | "ELECTROCARDIOGRAMA"
  | "ECODOPPLER"
  | "ERGOMETRIA"
  | "RADIOTORAX"
  | "ANALISIS"
  | "RMCARDIACA"
  | "TCCARDIACA"
  | "HOLTER"
  | "MAPA";

export interface Estudio {
  id?: number;
  tipoEstudio: TipoEstudio;
  fechaEstudio: string;
  rutaEstudio?: string | null;
  observaciones?: string | null;
  fechaCreacion?: string | null;
  informeId?: number | null;
  turnoId?: number | null;
}
