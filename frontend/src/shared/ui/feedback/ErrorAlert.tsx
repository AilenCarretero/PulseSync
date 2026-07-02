import { IconAlert } from "@/shared/ui/icons";

/**
 * Alerta inline de error (no es un toast). Se usa dentro de formularios o
 * tarjetas para mostrar el mensaje proveniente de una `ApiError`.
 */
export function ErrorAlert({ message }: { message: string }) {
  return (
    <div className="alert alert-error">
      <IconAlert size={17} className="mt-px flex-shrink-0" />
      <span>{message}</span>
    </div>
  );
}
