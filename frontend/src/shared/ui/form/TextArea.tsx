import type { TextareaHTMLAttributes } from "react";

/**
 * `<textarea>` con el estilo del sistema (`.textarea`) y soporte para
 * estado de error. Útil para motivos, observaciones, notas, etc.
 */
export function TextArea({
  error,
  ...props
}: TextareaHTMLAttributes<HTMLTextAreaElement> & { error?: boolean }) {
  return <textarea className={`textarea ${error ? "error" : ""}`} {...props} />;
}
