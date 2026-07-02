/**
 * Indicador de carga estándar: spinner + texto.
 * Se usa de placeholder mientras se resuelven llamadas a la API
 * (típicamente combinado con `useAsync`).
 */
export function Loading({ label = "Cargando..." }: { label?: string }) {
  return (
    <div className="loading">
      <span className="spinner" /> {label}
    </div>
  );
}
