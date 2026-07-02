import { http } from "@/shared/api";
import type { Usuario } from "../model/types";

/**
 * Cliente del endpoint `/usuarios` del backend.
 *
 * CRUD básico de usuarios + búsqueda por email. Lo usan principalmente
 * los formularios de alta del admin (crear paciente o médico requiere
 * dar de alta primero el usuario asociado).
 */
export const usuariosApi = {
  listar: () => http.get<Usuario[]>("/usuarios"),
  crear: (u: Usuario) => http.post<Usuario>("/usuarios", u),
  actualizar: (id: number, u: Usuario) => http.put<Usuario>(`/usuarios/${id}`, u),
  eliminar: (id: number) => http.del<void>(`/usuarios/${id}`),
  porEmail: (email: string) => http.get<Usuario>("/usuarios/por-email", { email }),
};
