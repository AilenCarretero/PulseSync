/**
 * Formatea un importe como moneda argentina (ARS), sin decimales.
 * Devuelve "—" si el valor es null/undefined, lo que permite usarlo
 * directamente en tablas sin agregar ternarios.
 */
export function formatMoneda(valor?: number | null): string {
  if (valor == null) return "—";
  return new Intl.NumberFormat("es-AR", {
    style: "currency",
    currency: "ARS",
    maximumFractionDigits: 0,
  }).format(valor);
}
