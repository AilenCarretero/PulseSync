import { Modal } from "./Modal";

/**
 * Dialog estándar de confirmación (estilo "¿Estás seguro?").
 *
 * Encapsula `Modal` con un botón de cancelar y otro de confirmar. Si la
 * acción es destructiva (eliminar, cancelar turno, etc.) se pasa
 * `danger` y el botón principal se pinta de rojo.
 */
export function ConfirmDialog({
  title,
  message,
  confirmLabel = "Confirmar",
  danger,
  onConfirm,
  onCancel,
  busy,
}: {
  title: string;
  message: string;
  confirmLabel?: string;
  danger?: boolean;
  onConfirm: () => void;
  onCancel: () => void;
  busy?: boolean;
}) {
  return (
    <Modal
      title={title}
      onClose={onCancel}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onCancel} disabled={busy}>
            Cancelar
          </button>
          <button className={`btn ${danger ? "btn-danger" : "btn-primary"}`} onClick={onConfirm} disabled={busy}>
            {busy ? "Procesando..." : confirmLabel}
          </button>
        </>
      }
    >
      <p className="text-muted">{message}</p>
    </Modal>
  );
}
