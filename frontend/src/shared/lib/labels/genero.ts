import type { Genero } from "@/shared/api";

/**
 * Mapa de género → etiqueta legible y listado ordenado para alimentar
 * selects/dropdowns. Centraliza la presentación del enum del backend.
 */
export const generoLabel: Record<Genero, string> = {
  FEMENINO: "Femenino",
  MASCULINO: "Masculino",
};

export const GENEROS: Genero[] = ["FEMENINO", "MASCULINO"];
