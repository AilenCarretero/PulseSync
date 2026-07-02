import { http } from "@/shared/api";
import type { Disponibilidad, SlotDisponible } from "../model/types";

/**
 * Cliente del endpoint `/disponibilidades`.
 *
 * Lo usa el panel del admin para cargar y eliminar franjas horarias por
 * médico, y el wizard de reserva del paciente para consultar los huecos
 * libres entre dos fechas a través del endpoint `slots`.
 */
export const disponibilidadesApi = {
  porMedico: (medicoId: number) =>
    http.get<Disponibilidad[]>(`/disponibilidades/medico/${medicoId}`),
  crearParaMedico: (medicoId: number, d: Disponibilidad) =>
    http.post<Disponibilidad>(`/disponibilidades/medico/${medicoId}`, d),
  eliminar: (id: number) => http.del<void>(`/disponibilidades/${id}`),
  // Slots libres del médico entre dos fechas (para el wizard de reserva del paciente).
  slots: (medicoId: number, desde: string, hasta: string) =>
    http.get<SlotDisponible[]>(`/disponibilidades/medico/${medicoId}/slots`, { desde, hasta }),
};
