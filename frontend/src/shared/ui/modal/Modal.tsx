import { useEffect, type ReactNode } from "react";
import { IconClose } from "@/shared/ui/icons";

/**
 * Modal base de la app.
 *
 * Incluye los comportamientos esperados de un dialog:
 *  - Cierra con la tecla Escape.
 *  - Cierra haciendo click fuera del cuerpo (sobre el overlay).
 *  - Bloquea el scroll del body mientras está abierto.
 *  - Acepta un `footer` para botones de acción y un tamaño opcional `lg`.
 *
 * Es el bloque base que reutilizan `ConfirmDialog` y los formularios en
 * modal (alta/edición de pacientes, médicos, turnos, etc.).
 */
export function Modal({
  title,
  onClose,
  children,
  footer,
  size,
}: {
  title: string;
  onClose: () => void;
  children: ReactNode;
  footer?: ReactNode;
  size?: "lg";
}) {
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") onClose();
    };
    window.addEventListener("keydown", onKey);
    document.body.style.overflow = "hidden";
    return () => {
      window.removeEventListener("keydown", onKey);
      document.body.style.overflow = "";
    };
  }, [onClose]);

  return (
    <div className="modal-overlay" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
      <div className={`modal ${size === "lg" ? "modal-lg" : ""}`} role="dialog" aria-modal="true">
        <div className="modal-header">
          <h3>{title}</h3>
          <button className="btn-icon" onClick={onClose} aria-label="Cerrar">
            <IconClose size={18} />
          </button>
        </div>
        <div className="modal-body">{children}</div>
        {footer && <div className="modal-footer">{footer}</div>}
      </div>
    </div>
  );
}
