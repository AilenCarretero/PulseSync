import type { ReactNode } from "react";

/**
 * Estado vacío reutilizable: ícono, título y un hint opcional.
 * Se muestra cuando una lista o tabla no tiene datos, para evitar dejar
 * espacios en blanco y dar contexto al usuario.
 */
export function EmptyState({
  icon,
  title,
  hint,
}: {
  icon?: ReactNode;
  title: string;
  hint?: string;
}) {
  return (
    <div className="empty-state">
      {icon}
      <p>{title}</p>
      {hint && <p className="text-sm text-faint">{hint}</p>}
    </div>
  );
}
