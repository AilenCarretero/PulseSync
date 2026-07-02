import { useMemo, useState, type ReactNode } from "react";
import { ApiError } from "@/shared/api";
import { Loading, TextInput, useToast } from "@/shared/ui";
import { useAsync } from "@/shared/lib";
import { tipoTurnoLabel, type TipoTurno } from "@/entities/appointment";
import { tipoEstudioLabel, TIPOS_ESTUDIO } from "@/entities/study";
import { tarifasApi, type Tarifa, type TarifaEstudio } from "@/entities/tarifa";

// Conceptos de turno que se cobran. El "Estudio" genérico se cubre con los
// precios por estudio de la sección de abajo.
const CONCEPTOS_TURNO: TipoTurno[] = ["CONSULTA", "CONTROL"];

/**
 * Gestión de precios para el administrador.
 *
 * Dos secciones: el precio por tipo de turno (consulta / control) y el precio
 * por cada tipo de estudio (Holter, ergometría, etc.). Siempre se listan todos
 * los conceptos —aunque todavía no tengan precio— y cada fila se guarda de forma
 * independiente, creando el precio si aún no existe.
 */
export function AdminTarifasPage() {
  const tarifas = useAsync<Tarifa[]>(() => tarifasApi.listar(), []);
  const estudios = useAsync<TarifaEstudio[]>(() => tarifasApi.listarEstudios(), []);

  // Mapas tipo -> monto para precargar cada fila (0 si todavía no tiene precio).
  const montoTurno = useMemo(() => {
    const m = new Map<string, number>();
    (tarifas.data ?? []).forEach((t) => m.set(t.tipoTurno, t.monto));
    return m;
  }, [tarifas.data]);

  const montoEstudio = useMemo(() => {
    const m = new Map<string, number>();
    (estudios.data ?? []).forEach((t) => m.set(t.tipoEstudio, t.monto));
    return m;
  }, [estudios.data]);

  const cargando = tarifas.loading || estudios.loading;

  return (
    <>
      <div className="page-head">
        <div>
          <h2>Precios</h2>
          <p>Precios por tipo de turno y por estudio. Editá los montos cuando cambien.</p>
        </div>
      </div>

      <div className="card card-pad mb-4">
        <h3 className="mb-3">Consultas y controles</h3>
        {cargando ? (
          <Loading />
        ) : (
          <TablaPrecios>
            {CONCEPTOS_TURNO.map((tipo) => (
              <PrecioRow
                key={tipo}
                label={tipoTurnoLabel[tipo]}
                montoInicial={montoTurno.get(tipo) ?? 0}
                onGuardar={async (monto) => {
                  await tarifasApi.actualizar(tipo, monto);
                  tarifas.reload();
                }}
              />
            ))}
          </TablaPrecios>
        )}
      </div>

      <div className="card card-pad">
        <h3 className="mb-3">Estudios</h3>
        <p className="mb-3 text-sm text-muted">Cada estudio tiene su propio precio.</p>
        {cargando ? (
          <Loading />
        ) : (
          <TablaPrecios>
            {TIPOS_ESTUDIO.map((tipo) => (
              <PrecioRow
                key={tipo}
                label={tipoEstudioLabel[tipo]}
                montoInicial={montoEstudio.get(tipo) ?? 0}
                onGuardar={async (monto) => {
                  await tarifasApi.actualizarEstudio(tipo, monto);
                  estudios.reload();
                }}
              />
            ))}
          </TablaPrecios>
        )}
      </div>
    </>
  );
}

function TablaPrecios({ children }: { children: ReactNode }) {
  return (
    <div className="table-wrap">
      {/* Anchos fijos para que ambas tablas (consultas y estudios) queden alineadas
          entre sí, sin importar el largo del texto de cada concepto. */}
      <table className="table" style={{ tableLayout: "fixed", width: "100%" }}>
        <colgroup>
          <col style={{ width: "300px" }} />
          <col />
          <col style={{ width: "140px" }} />
        </colgroup>
        <thead>
          <tr>
            <th>Concepto</th>
            <th>Precio</th>
            <th></th>
          </tr>
        </thead>
        <tbody>{children}</tbody>
      </table>
    </div>
  );
}

/** Fila editable de un precio: input del monto + botón Guardar independiente. */
function PrecioRow({
  label,
  montoInicial,
  onGuardar,
}: {
  label: string;
  montoInicial: number;
  onGuardar: (monto: number) => Promise<void>;
}) {
  const toast = useToast();
  const [monto, setMonto] = useState<string>(String(montoInicial ?? ""));
  const [busy, setBusy] = useState(false);

  const guardar = async () => {
    const valor = Number(monto);
    if (Number.isNaN(valor) || valor < 0) {
      toast.error("Ingresá un monto válido");
      return;
    }
    setBusy(true);
    try {
      await onGuardar(valor);
      toast.success("Precio actualizado");
    } catch (err) {
      toast.error("No se pudo actualizar", err instanceof ApiError ? err.message : undefined);
    } finally {
      setBusy(false);
    }
  };

  return (
    <tr>
      <td className="td-strong" style={{ verticalAlign: "middle" }}>{label}</td>
      <td style={{ verticalAlign: "middle" }}>
        <div style={{ display: "flex", flexDirection: "row", alignItems: "center", gap: 6, maxWidth: 220 }}>
          <span className="text-muted">$</span>
          <TextInput
            type="number"
            min={0}
            step={100}
            value={monto}
            onChange={(e) => setMonto(e.target.value)}
          />
        </div>
      </td>
      <td style={{ verticalAlign: "middle" }}>
        <button className="btn btn-primary" disabled={busy} onClick={guardar}>
          {busy ? "Guardando..." : "Guardar"}
        </button>
      </td>
    </tr>
  );
}
