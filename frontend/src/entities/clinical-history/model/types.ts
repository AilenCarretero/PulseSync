/**
 * Modelo de Historia Clínica: contenedor de los estudios e informes de
 * un paciente. Se crea automáticamente al darlo de alta (o bajo demanda
 * la primera vez que un profesional carga un registro).
 */
export interface HistoriaClinica {
  id?: number;
  fechaCreacion: string;
  observacionGeneral?: string | null;
  rutaHistoriaPDF?: string | null;
}
