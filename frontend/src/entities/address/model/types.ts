/**
 * Modelo de Dirección postal.
 * Se asocia opcionalmente a pacientes, médicos y centros médicos.
 */
export interface Direccion {
  id?: number;
  calle: string;
  numero: string;
  piso?: string | null;
  departamento?: string | null;
  localidad: string;
  provincia: string;
  pais: string;
}
