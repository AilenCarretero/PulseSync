/**
 * Sistema de notificaciones tipo "toast".
 *
 * Provee un contexto global (`ToastContext`) con los métodos `success`,
 * `error`, `info` y `toast(kind, ...)` que cualquier componente puede usar
 * vía `useToast()`. Los toasts se apilan en la esquina superior derecha y
 * se autodestruyen a los 4.5 segundos.
 *
 * El proveedor renderiza la pila junto al árbol hijo, por eso debe envolver
 * la aplicación a un nivel suficientemente alto (ver `app/providers`).
 */
import { createContext, useCallback, useState, type ReactNode } from "react";
import { IconCheck, IconAlert, IconClose, IconBell } from "@/shared/ui/icons";

type ToastKind = "success" | "error" | "info";
interface ToastItem {
  id: number;
  kind: ToastKind;
  title: string;
  message?: string;
}

export interface ToastContextValue {
  toast: (kind: ToastKind, title: string, message?: string) => void;
  success: (title: string, message?: string) => void;
  error: (title: string, message?: string) => void;
  info: (title: string, message?: string) => void;
}

export const ToastContext = createContext<ToastContextValue | null>(null);

export function ToastProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<ToastItem[]>([]);

  const remove = useCallback((id: number) => {
    setItems((prev) => prev.filter((t) => t.id !== id));
  }, []);

  const toast = useCallback(
    (kind: ToastKind, title: string, message?: string) => {
      const id = Date.now() + Math.random();
      setItems((prev) => [...prev, { id, kind, title, message }]);
      window.setTimeout(() => remove(id), 4500);
    },
    [remove],
  );

  const value: ToastContextValue = {
    toast,
    success: (t, m) => toast("success", t, m),
    error: (t, m) => toast("error", t, m),
    info: (t, m) => toast("info", t, m),
  };

  return (
    <ToastContext.Provider value={value}>
      {children}
      <div className="toast-stack">
        {items.map((t) => (
          <div key={t.id} className={`toast ${t.kind}`}>
            <span
              className="mt-px leading-none"
              style={{ color: iconColor(t.kind) }}
            >
              {t.kind === "success" ? <IconCheck size={18} /> : t.kind === "error" ? <IconAlert size={18} /> : <IconBell size={18} />}
            </span>
            <div className="flex-1">
              <div className="toast-title">{t.title}</div>
              {t.message && <div className="toast-msg">{t.message}</div>}
            </div>
            <button className="btn-icon" onClick={() => remove(t.id)} aria-label="Cerrar">
              <IconClose size={15} />
            </button>
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  );
}

function iconColor(kind: ToastKind): string {
  return kind === "success" ? "var(--success)" : kind === "error" ? "var(--danger)" : "var(--info)";
}
