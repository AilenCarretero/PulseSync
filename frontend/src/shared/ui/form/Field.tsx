import type { ReactNode } from "react";

/**
 * Wrapper de campo de formulario.
 *
 * Estandariza la presentación de un input: etiqueta, asterisco de
 * requerido, hint y mensaje de error. Si se pasa `full`, el campo ocupa
 * el ancho completo de un `form-grid`. El input concreto (text, select,
 * textarea, etc.) se pasa como children para mantener flexibilidad.
 */
export function Field({
  label,
  error,
  hint,
  required,
  children,
  full,
}: {
  label: string;
  error?: string;
  hint?: string;
  required?: boolean;
  children: ReactNode;
  full?: boolean;
}) {
  return (
    <div className={`field ${full ? "full" : ""}`}>
      <label>
        {label} {required && <span className="text-danger">*</span>}
      </label>
      {children}
      {hint && !error && <span className="hint">{hint}</span>}
      {error && <span className="field-error-text">{error}</span>}
    </div>
  );
}
