import type { InputHTMLAttributes } from "react";

/**
 * `<input>` con el estilo del sistema (`.input`) y soporte para estado
 * de error. Acepta todas las props nativas del input HTML para no
 * limitar su uso.
 */
export function TextInput({
  error,
  ...props
}: InputHTMLAttributes<HTMLInputElement> & { error?: boolean }) {
  return <input className={`input ${error ? "error" : ""}`} {...props} />;
}
