import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth, homePathForRol } from "@/features/auth/session";
import { ProtectedRoute } from "@/features/auth/protected-route";
import { LoginPage } from "@/pages/login";
import { RegisterPage } from "@/pages/register";
import { PasswordRecoveryPage } from "@/pages/password-recovery";
import { ResetPasswordPage } from "@/pages/reset-password";
import { PagoRetornoPage } from "@/pages/pago-retorno";
import { PatientPortal } from "./portals/PatientPortal";
import { DoctorPortal } from "./portals/DoctorPortal";
import { AdminPortal } from "./portals/AdminPortal";

/**
 * Router principal de la aplicación.
 *
 * Define las rutas top-level del sitio:
 *  - Páginas públicas (login, registro, recuperación / restablecimiento de
 *    contraseña). Si el usuario ya tiene sesión activa, se lo redirige a su
 *    portal correspondiente para evitar que vuelva a ver el login.
 *  - Rutas privadas agrupadas por rol bajo <ProtectedRoute>. Cada portal
 *    (paciente, médico, admin) define internamente sus propias sub-rutas.
 *  - Cualquier ruta no reconocida cae en un redirect: al portal del usuario
 *    si hay sesión, o al login si no la hay.
 */
export function AppRouter() {
  const { user } = useAuth();

  return (
    <Routes>
      <Route
        path="/login"
        element={user ? <Navigate to={homePathForRol(user.rol)} replace /> : <LoginPage />}
      />
      <Route
        path="/registro"
        element={user ? <Navigate to={homePathForRol(user.rol)} replace /> : <RegisterPage />}
      />
      <Route
        path="/recuperar-contrasena"
        element={user ? <Navigate to={homePathForRol(user.rol)} replace /> : <PasswordRecoveryPage />}
      />
      <Route
        path="/restablecer-contrasena"
        element={user ? <Navigate to={homePathForRol(user.rol)} replace /> : <ResetPasswordPage />}
      />

      {/* Retorno de Mercado Pago (pública: MP redirige acá tras el checkout). */}
      <Route path="/pago/:estado" element={<PagoRetornoPage />} />

      <Route element={<ProtectedRoute rol="PACIENTE" />}>
        <Route path="/paciente/*" element={<PatientPortal />} />
      </Route>

      <Route element={<ProtectedRoute rol="MEDICO" />}>
        <Route path="/medico/*" element={<DoctorPortal />} />
      </Route>

      <Route element={<ProtectedRoute rol="ADMIN" />}>
        <Route path="/admin/*" element={<AdminPortal />} />
      </Route>

      <Route path="/" element={<Navigate to={user ? homePathForRol(user.rol) : "/login"} replace />} />
      <Route path="*" element={<Navigate to={user ? homePathForRol(user.rol) : "/login"} replace />} />
    </Routes>
  );
}
