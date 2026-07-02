import { useMemo, useState } from "react";
import { useAuth } from "@/features/auth/session";
import { useAsync, formatFecha, formatHora, hoyISO, sumarDiasISO } from "@/shared/lib";
import { turnosApi, type Turno } from "@/entities/appointment";
import { useTurnosRealtime } from "@/shared/realtime/useTurnosRealtime";
import { IconBell, IconCheck, IconClock, IconTrash } from "@/shared/ui/icons";

/**
 * Campana de notificaciones del paciente. Las notificaciones se DERIVAN de sus
 * turnos (turno confirmado, turno mañana) y se actualizan en tiempo real con el
 * WebSocket. Permite borrarlas todas (se ocultan) y muestra un "!" cuando hay
 * novedades sin ver. Para roles que no son paciente, es una campana inerte.
 */
interface Noti {
  id: string;
  tipo: "confirmado" | "recordatorio";
  texto: string;
}

function leerSet(key: string): Set<string> {
  try {
    return new Set(JSON.parse(localStorage.getItem(key) ?? "[]") as string[]);
  } catch {
    return new Set();
  }
}
function guardarSet(key: string, set: Set<string>) {
  localStorage.setItem(key, JSON.stringify([...set]));
}

export function NotificationsBell() {
  const { user } = useAuth();
  const pacienteId = user?.pacienteId ?? null;

  const turnos = useAsync<Turno[]>(
    () => (pacienteId ? turnosApi.porPaciente(pacienteId) : Promise.resolve([])),
    [pacienteId],
  );
  // Tiempo real: ante cualquier cambio de turnos, recargamos para re-derivar.
  useTurnosRealtime(() => {
    if (pacienteId) turnos.reload();
  });

  const dismissedKey = `noti_dismissed_${pacienteId ?? "x"}`;
  const seenKey = `noti_seen_${pacienteId ?? "x"}`;
  const [open, setOpen] = useState(false);
  const [dismissed, setDismissed] = useState<Set<string>>(() => leerSet(dismissedKey));
  const [seen, setSeen] = useState<Set<string>>(() => leerSet(seenKey));

  const notis = useMemo<Noti[]>(() => {
    const hoy = hoyISO();
    const manana = sumarDiasISO(hoy, 1);
    const out: Noti[] = [];
    for (const t of turnos.data ?? []) {
      if (!t.id) continue;
      if (t.fecha === manana && (t.estadoTurno === "CONFIRMADO" || t.estadoTurno === "PENDIENTE")) {
        out.push({
          id: `man-${t.id}`,
          tipo: "recordatorio",
          texto: `Tenés un turno mañana a las ${formatHora(t.hora)}.`,
        });
      }
      if (t.estadoTurno === "CONFIRMADO") {
        out.push({
          id: `conf-${t.id}`,
          tipo: "confirmado",
          texto: `Tu turno del ${formatFecha(t.fecha)} (${formatHora(t.hora)}) está confirmado.`,
        });
      }
    }
    return out.filter((n) => !dismissed.has(n.id));
  }, [turnos.data, dismissed]);

  const hayNuevas = notis.some((n) => !seen.has(n.id));

  const toggle = () => {
    const next = !open;
    setOpen(next);
    if (next && notis.length) {
      const s = new Set(seen);
      notis.forEach((n) => s.add(n.id));
      setSeen(s);
      guardarSet(seenKey, s);
    }
  };

  const borrarTodas = () => {
    const d = new Set(dismissed);
    notis.forEach((n) => d.add(n.id));
    setDismissed(d);
    guardarSet(dismissedKey, d);
  };

  // Roles sin paciente: campana inerte (sin menú).
  if (!pacienteId) {
    return (
      <button className="btn-icon" aria-label="Notificaciones">
        <IconBell size={20} />
      </button>
    );
  }

  return (
    <div style={{ position: "relative" }}>
      <button className="btn-icon" aria-label="Notificaciones" onClick={toggle}>
        <IconBell size={20} />
        {hayNuevas && !open && (
          <span
            style={{
              position: "absolute",
              top: 1,
              right: 1,
              minWidth: 16,
              height: 16,
              padding: "0 4px",
              borderRadius: 999,
              background: "var(--color-danger, #dc2626)",
              color: "#fff",
              fontSize: 11,
              fontWeight: 700,
              display: "grid",
              placeItems: "center",
              lineHeight: 1,
            }}
          >
            !
          </span>
        )}
      </button>

      {open && (
        <>
          {/* Backdrop para cerrar al hacer clic afuera. */}
          <div
            onClick={() => setOpen(false)}
            style={{ position: "fixed", inset: 0, zIndex: 40 }}
          />
          <div
            className="card"
            style={{
              position: "absolute",
              right: 0,
              top: "calc(100% + 8px)",
              width: 330,
              maxHeight: 400,
              overflowY: "auto",
              zIndex: 50,
              padding: 0,
            }}
          >
            <div
              className="row-between"
              style={{ padding: "12px 14px", borderBottom: "1px solid var(--border)" }}
            >
              <strong>Notificaciones</strong>
              {notis.length > 0 && (
                <button className="btn-icon text-danger" title="Borrar todas" onClick={borrarTodas}>
                  <IconTrash size={17} />
                </button>
              )}
            </div>

            {notis.length === 0 ? (
              <div className="text-sm text-muted" style={{ padding: "22px 14px", textAlign: "center" }}>
                No tenés notificaciones
              </div>
            ) : (
              notis.map((n) => (
                <div
                  key={n.id}
                  className="row"
                  style={{
                    gap: 10,
                    padding: "11px 14px",
                    borderBottom: "1px solid var(--border)",
                    alignItems: "flex-start",
                  }}
                >
                  <span
                    style={{
                      marginTop: 2,
                      color:
                        n.tipo === "confirmado"
                          ? "var(--color-success, #16a34a)"
                          : "var(--primary)",
                    }}
                  >
                    {n.tipo === "confirmado" ? <IconCheck size={18} /> : <IconClock size={18} />}
                  </span>
                  <span className="text-sm">{n.texto}</span>
                </div>
              ))
            )}
          </div>
        </>
      )}
    </div>
  );
}
