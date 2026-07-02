import { Navigate, Outlet } from "react-router-dom";
import { useAuth, homePathForRol } from "@/features/auth/session";
import type { Rol } from "@/entities/user";

/**
 * Guarda de ruta. Se usa como ruta padre de los portales privados.
 *
 *  - Sin sesión activa  → redirige al login.
 *  - Sesión de otro rol → redirige al portal del rol real (impide que un
 *    paciente entre a `/admin`, por ejemplo).
 *  - En caso correcto   → renderiza las rutas hijas con `<Outlet>`.
 */
export function ProtectedRoute({ rol }: { rol?: Rol }) {
  const { user } = useAuth();

  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (rol && user.rol !== rol) {
    // Logueado pero con un rol distinto: lo mandamos a su portal.
    return <Navigate to={homePathForRol(user.rol)} replace />;
  }
  return <Outlet />;
}
