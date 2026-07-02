import type { SelectHTMLAttributes } from "react";

/**
 * `<select>` con el estilo del sistema (`.select`) y soporte para estado
 * de error. Las `<option>` se pasan como children.
 */
export function Select({
  error,
  children,
  ...props
}: SelectHTMLAttributes<HTMLSelectElement> & { error?: boolean }) {
  return (
    <select className={`select ${error ? "error" : ""}`} {...props}>
      {children}
    </select>
  );
}
