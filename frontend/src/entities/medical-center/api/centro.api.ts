import { http } from "@/shared/api";
import type { CentroMedico } from "../model/types";

/**
 * Cliente del endpoint `/centros-medicos`. Hoy alcanza con listar y crear
 * porque el centro es único, pero queda preparado para futuras sucursales.
 */
export const centrosApi = {
  listar: () => http.get<CentroMedico[]>("/centros-medicos"),
  crear: (c: CentroMedico) => http.post<CentroMedico>("/centros-medicos", c),
};
