import { http } from "@/shared/api";
import type { Estudio } from "../model/types";

/**
 * Cliente del endpoint `/estudios`.
 *
 * Permite crear un estudio dentro de una historia clínica, listar los
 * más recientes y manejar los archivos PDF asociados (subida en
 * multipart y descarga como Blob para disparar el `descargarBlob` del
 * lado del cliente).
 */
export const estudiosApi = {
  crearParaHistoria: (historiaId: number, e: Estudio) =>
    http.post<Estudio>(`/estudios/historia/${historiaId}`, e),
  recientes: () => http.get<Estudio[]>("/estudios/recientes"),
  // Sube el PDF del estudio (multipart). Backend valida tipo y tamaño.
  subirArchivo: (estudioId: number, file: File) =>
    http.upload<Estudio>(`/estudios/${estudioId}/archivo`, file),
  // Descarga el PDF como Blob (audita en backend).
  descargarArchivo: (estudioId: number) => http.download(`/estudios/${estudioId}/archivo`),
};
