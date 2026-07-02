/**
 * Devuelve las iniciales (primera letra del nombre + primera del apellido)
 * para usarlas como contenido textual del componente `avatar`. Si no hay
 * datos, cae a `"?"` para no romper el layout.
 */
export function iniciales(nombre?: string | null, apellido?: string | null): string {
  const n = nombre?.trim()?.[0] ?? "";
  const a = apellido?.trim()?.[0] ?? "";
  const result = (n + a).toUpperCase();
  return result || "?";
}
