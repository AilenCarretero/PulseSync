import { http } from "@/shared/api";
import type { Paciente } from "../model/types";

/**
 * Cliente del endpoint `/pacientes`. CRUD de pacientes + búsqueda por id.
 * Lo consumen los portales del paciente (auto-consulta) y del admin (ABM).
 */
export const pacientesApi = {
  listar: () => http.get<Paciente[]>("/pacientes"),
  buscarPorId: (id: number) => http.get<Paciente>(`/pacientes/${id}`),
  crear: (p: Paciente) => http.post<Paciente>("/pacientes", p),
  actualizar: (id: number, p: Paciente) => http.put<Paciente>(`/pacientes/${id}`, p),
  eliminar: (id: number) => http.del<void>(`/pacientes/${id}`),
};
