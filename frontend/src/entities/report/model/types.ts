/**
 * Modelo de Informe médico: anotaciones que un profesional emite sobre
 * un Estudio cargado en la historia clínica del paciente.
 * Es la pieza que cierra el ciclo "estudio diagnóstico → informe médico".
 */
export interface Informe {
  id?: number;
  anotaciones?: string | null;
  fechaEmision: string;
  rutaInforme?: string | null;
  estudioId?: number | null;
}
