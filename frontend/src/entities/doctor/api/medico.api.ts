import { http } from "@/shared/api";
import type { Medico } from "../model/types";

/**
 * Cliente del endpoint `/medicos`. CRUD + búsquedas auxiliares
 * (por id y por especialidad) usadas en los formularios de reserva y
 * el panel de administración.
 */
export const medicosApi = {
  listar: () => http.get<Medico[]>("/medicos"),
  buscarPorId: (id: number) => http.get<Medico>(`/medicos/${id}`),
  crear: (m: Medico) => http.post<Medico>("/medicos", m),
  actualizar: (id: number, m: Medico) => http.put<Medico>(`/medicos/${id}`, m),
  eliminar: (id: number) => http.del<void>(`/medicos/${id}`),
  porEspecialidad: (especializacion: string) =>
    http.get<Medico[]>("/medicos/por-especialidad", { especializacion }),
};
