import { http } from "@/shared/api";
import type { Estudio } from "@/entities/study";
import type { Informe } from "@/entities/report";
import type { HistoriaClinica } from "../model/types";

/**
 * Cliente del endpoint `/historias-clinicas`.
 *
 * Permite obtener/crear/actualizar la historia clínica de un paciente y
 * listar las colecciones asociadas (estudios e informes), que es como se
 * arma la vista de "Historia Clínica" del paciente y la ficha clínica
 * que ve el médico.
 */
export const historiasApi = {
  porPaciente: (pacienteId: number) =>
    http.get<HistoriaClinica>(`/historias-clinicas/paciente/${pacienteId}`),
  crearParaPaciente: (pacienteId: number, h: HistoriaClinica) =>
    http.post<HistoriaClinica>(`/historias-clinicas/paciente/${pacienteId}`, h),
  actualizar: (id: number, h: HistoriaClinica) =>
    http.put<HistoriaClinica>(`/historias-clinicas/${id}`, h),
  estudios: (historiaId: number) =>
    http.get<Estudio[]>(`/historias-clinicas/${historiaId}/estudios`),
  informes: (historiaId: number) =>
    http.get<Informe[]>(`/historias-clinicas/${historiaId}/informes`),
};
