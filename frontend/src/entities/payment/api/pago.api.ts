import { http } from "@/shared/api";
import type { MetodoPago, Pago } from "../model/types";

/**
 * Cliente del endpoint `/pagos`.
 *
 * Cubre el listado, la creación del pago de un turno (el monto lo calcula el
 * backend desde la tarifa vigente) y la acreditación, que dispara el comprobante.
 */
export const pagosApi = {
  listar: () => http.get<Pago[]>("/pagos"),
  buscarPorId: (id: number) => http.get<Pago>(`/pagos/${id}`),
  // Crea el pago de un turno con el monto de su tarifa (estado PENDIENTE).
  crearParaTurno: (turnoId: number, metodo: MetodoPago) =>
    http.post<Pago>(`/pagos/para-turno/${turnoId}?metodo=${metodo}`),
  // Acredita el pago (APROBADO) y dispara el comprobante hacia el paciente.
  aprobar: (id: number) => http.patch<Pago>(`/pagos/${id}/aprobar`),
  // Crea la preferencia de Mercado Pago y devuelve la URL de checkout (init_point).
  crearPreferenciaMercadoPago: (id: number) =>
    http.post<{ initPoint: string }>(`/pagos/${id}/mercadopago/preferencia`),
};
