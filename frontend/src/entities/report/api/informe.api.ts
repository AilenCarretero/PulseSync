import { http } from "@/shared/api";
import type { Informe } from "../model/types";

/**
 * Cliente del endpoint `/informes`.
 *
 * El backend espera que cada informe se cree dentro de una historia
 * clínica; opcionalmente puede asociarse a un estudio puntual (que es
 * lo que hace la pantalla "Estudios pendientes" del médico).
 */
export const informesApi = {
  crearParaHistoria: (historiaId: number, i: Informe) =>
    http.post<Informe>(`/informes/historia/${historiaId}`, i),
  recientes: () => http.get<Informe[]>("/informes/recientes"),
};
