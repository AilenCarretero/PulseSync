import { useCallback, useEffect, useState } from "react";
import { ApiError } from "@/shared/api";

interface AsyncState<T> {
  data: T | null;
  loading: boolean;
  error: string | null;
  reload: () => void;
}

/**
 * Hook genérico para resolver llamadas asíncronas (típicamente fetchs).
 *
 * - Ejecuta `fn` al montar y cada vez que cambian las `deps`.
 * - Cancela limpiamente actualizaciones de estado si el componente se
 *   desmonta o las deps cambian antes de que la promesa termine, evitando
 *   warnings de React por estado actualizado en un componente desmontado.
 * - Traduce automáticamente `ApiError` a un mensaje legible.
 * - Devuelve `{ data, loading, error, reload }`. `reload()` fuerza una
 *   nueva ejecución sin tener que mover las deps.
 *
 * Es la base de prácticamente todas las pantallas que consumen la API.
 */
export function useAsync<T>(fn: () => Promise<T>, deps: unknown[] = []): AsyncState<T> {
  const [data, setData] = useState<T | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // eslint-disable-next-line react-hooks/exhaustive-deps
  const memoFn = useCallback(fn, deps);

  const run = useCallback(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    memoFn()
      .then((res) => {
        if (!cancelled) setData(res);
      })
      .catch((err) => {
        if (!cancelled) setError(err instanceof ApiError ? err.message : "Error al cargar los datos.");
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [memoFn]);

  const [nonce, setNonce] = useState(0);
  useEffect(() => run(), [run, nonce]);

  return { data, loading, error, reload: () => setNonce((n) => n + 1) };
}
