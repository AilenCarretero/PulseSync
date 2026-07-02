import { useContext } from "react";
import { ToastContext, type ToastContextValue } from "./ToastProvider";

/**
 * Hook de acceso al sistema de notificaciones. Devuelve los métodos para
 * disparar toasts (`success`, `error`, `info` y el genérico `toast`).
 * Lanza un error explícito si se usa fuera del `<ToastProvider>`.
 */
export function useToast(): ToastContextValue {
  const ctx = useContext(ToastContext);
  if (!ctx) throw new Error("useToast debe usarse dentro de <ToastProvider>");
  return ctx;
}
