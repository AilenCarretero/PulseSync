import { http } from "@/shared/api";
import type { ProfesionalDemandado } from "@/entities/doctor";
import type {
  PicoHorario,
  Turno,
  TurnosPorDia,
  TurnosPorEspecialidad,
} from "../model/types";

/**
 * Cliente del endpoint `/turnos`.
 *
 * Cubre el CRUD básico, el endpoint específico `agendar` (que aplica las
 * reglas de negocio de reserva) y la cancelación con la regla de 72hs
 * del backend, además de varios endpoints de reporting que alimentan
 * los KPIs del dashboard administrativo (turnos por día y especialidad,
 * picos horarios, ingresos y ausentismo).
 */
export const turnosApi = {
  listar: () => http.get<Turno[]>("/turnos"),
  buscarPorId: (id: number) => http.get<Turno>(`/turnos/${id}`),
  crear: (t: Turno) => http.post<Turno>("/turnos", t),
  agendar: (t: Turno) => http.post<Turno>("/turnos/agendar", t),
  // Cancela aplicando la regla de 72hs del backend (responde 422 si está fuera de plazo).
  cancelar: (id: number) => http.patch<Turno>(`/turnos/${id}/cancelar`),
  // Confirma un turno PENDIENTE (dispara la notificación de confirmación + Calendar).
  confirmar: (id: number) => http.patch<Turno>(`/turnos/${id}/confirmar`),
  actualizar: (id: number, t: Turno) => http.put<Turno>(`/turnos/${id}`, t),
  eliminar: (id: number) => http.del<void>(`/turnos/${id}`),
  porPaciente: (pacienteId: number) => http.get<Turno[]>(`/turnos/por-paciente/${pacienteId}`),
  porFechas: (desde: string, hasta: string) =>
    http.get<Turno[]>("/turnos/por-fechas", { desde, hasta }),
  ausentismo: (desde: string, hasta: string) =>
    http.get<number>("/turnos/ausentismo", { desde, hasta }),
  profesionalesDemandados: (top = 5) =>
    http.get<ProfesionalDemandado[]>("/turnos/profesionales-demandados", { top }),
  // KPIs adicionales (Recharts en el dashboard admin).
  turnosPorDia: (desde: string, hasta: string) =>
    http.get<TurnosPorDia[]>("/turnos/turnos-por-dia", { desde, hasta }),
  turnosPorEspecialidad: (desde: string, hasta: string) =>
    http.get<TurnosPorEspecialidad[]>("/turnos/turnos-por-especialidad", { desde, hasta }),
  ingresos: (desde: string, hasta: string) =>
    http.get<number>("/turnos/ingresos", { desde, hasta }),
  picosHorarios: (desde: string, hasta: string) =>
    http.get<PicoHorario[]>("/turnos/picos-horarios", { desde, hasta }),
};
