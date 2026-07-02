/**
 * Tipos del dominio Tarifa: el precio vigente para cada tipo de turno.
 * El admin los edita desde el panel; la reserva los usa para calcular el monto
 * del pago.
 */
import type { TipoTurno } from "@/entities/appointment";
import type { TipoEstudio } from "@/entities/study";

export interface Tarifa {
  id?: number;
  tipoTurno: TipoTurno;
  monto: number;
}

export interface TarifaEstudio {
  id?: number;
  tipoEstudio: TipoEstudio;
  monto: number;
}
