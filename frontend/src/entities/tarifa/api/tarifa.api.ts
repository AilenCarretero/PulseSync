import { http } from "@/shared/api";
import type { TipoTurno } from "@/entities/appointment";
import type { TipoEstudio } from "@/entities/study";
import type { Tarifa, TarifaEstudio } from "../model/types";

/**
 * Cliente del endpoint `/precio`.
 *
 * Lectura para cualquier usuario autenticado (la reserva necesita el precio) y
 * actualización del monto reservada al ADMIN.
 */
export const tarifasApi = {
  listar: () => http.get<Tarifa[]>("/precio"),
  // Actualiza (o crea) el precio de un tipo de turno (responde 403 si no sos ADMIN).
  actualizar: (tipoTurno: TipoTurno, monto: number) =>
    http.put<Tarifa>(`/precio/${tipoTurno}`, { monto }),
  // Precios por tipo de estudio.
  listarEstudios: () => http.get<TarifaEstudio[]>("/precio/estudios"),
  actualizarEstudio: (tipoEstudio: TipoEstudio, monto: number) =>
    http.put<TarifaEstudio>(`/precio/estudios/${tipoEstudio}`, { monto }),
  // Precio a cobrar para una selección (consulta, o estudio puntual).
  precio: (tipoTurno: TipoTurno, tipoEstudio?: TipoEstudio) =>
    http.get<number>("/precio/precio", { tipoTurno, tipoEstudio }),
};
