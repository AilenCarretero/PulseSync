import type { Rol } from "@/entities/user";

/**
 * Devuelve la ruta del portal que le corresponde a cada rol.
 * Se usa para redirigir tras login/registro o tras un acceso indebido a
 * una sección que no pertenece al rol del usuario.
 */
export function homePathForRol(rol: Rol): string {
  switch (rol) {
    case "ADMIN":
      return "/admin";
    case "MEDICO":
      return "/medico";
    case "PACIENTE":
      return "/paciente";
    default:
      return "/login";
  }
}
