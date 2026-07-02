/**
 * Control de paginación simple (Anterior / Página X de Y / Siguiente).
 * Presentacional: el estado de la página lo maneja la pantalla que lo usa.
 * No se renderiza si hay una sola página.
 */
interface PaginationProps {
  page: number;
  totalPages: number;
  onChange: (page: number) => void;
}

export function Pagination({ page, totalPages, onChange }: PaginationProps) {
  if (totalPages <= 1) return null;

  return (
    <div
      className="row mt-4"
      style={{ justifyContent: "center", alignItems: "center", gap: 10 }}
    >
      <button
        className="btn btn-ghost btn-sm"
        disabled={page <= 1}
        onClick={() => onChange(page - 1)}
      >
        Anterior
      </button>
      <span className="text-sm text-muted">
        Página {page} de {totalPages}
      </span>
      <button
        className="btn btn-ghost btn-sm"
        disabled={page >= totalPages}
        onClick={() => onChange(page + 1)}
      >
        Siguiente
      </button>
    </div>
  );
}
