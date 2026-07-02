import type { ReactNode } from "react";

/**
 * Etiqueta visual breve (estado, tipo, conteo). Acepta clases utilitarias
 * del sistema de diseño (`badge-success`, `badge-warning`, etc.) a través
 * de la prop `className` para variar su color.
 */
export function Badge({
  className = "badge-muted",
  children,
}: {
  className?: string;
  children: ReactNode;
}) {
  return <span className={`badge ${className}`}>{children}</span>;
}
