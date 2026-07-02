/**
 * Modelo del Centro Médico (la institución).
 * Hoy hay uno solo en producción, pero el modelo soporta múltiples y
 * cada turno guarda el `centroMedicoId` al que pertenece.
 */
export interface CentroMedico {
  id?: number;
  nombre: string;
  razonSocial: string;
  telefono?: string | null;
  email?: string | null;
  horarioApertura?: string | null;
  horarioCierre?: string | null;
  direccionId?: number | null;
}
