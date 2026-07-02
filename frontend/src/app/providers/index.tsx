import type { ReactNode } from "react";
import { BrowserRouter } from "react-router-dom";
import { ToastProvider } from "@/shared/ui";
import { AuthProvider } from "@/features/auth/session";

/**
 * Compone todos los providers globales de la app en el orden correcto.
 *
 * Anidación (de afuera hacia adentro):
 *   BrowserRouter  → habilita el router (useNavigate, useLocation, etc.).
 *   ToastProvider  → notificaciones; debe envolver a Auth para que Auth emita toasts.
 *   AuthProvider   → sesión + tokens JWT; expone el usuario al resto de la app.
 *
 * Cualquier provider nuevo de scope global se agrega acá manteniendo el orden
 * de dependencias.
 */
export function AppProviders({ children }: { children: ReactNode }) {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>{children}</AuthProvider>
      </ToastProvider>
    </BrowserRouter>
  );
}
