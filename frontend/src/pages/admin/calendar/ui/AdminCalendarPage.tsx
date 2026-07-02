import { useMemo, useState } from "react";
import {
  Badge,
  EmptyState,
  Loading,
  Modal,
  Select,
} from "@/shared/ui";
import {
  IconCalendar,
  IconChevronLeft,
  IconChevronRight,
} from "@/shared/ui/icons";
import {
  useAsync,
  formatHora,
  formatFechaLarga,
  hoyISO,
} from "@/shared/lib";
import { pacientesApi, type Paciente } from "@/entities/patient";
import { medicosApi, type Medico } from "@/entities/doctor";
import {
  turnosApi,
  estadoTurnoBadge,
  estadoTurnoLabel,
  tipoTurnoLabel,
  type Turno,
} from "@/entities/appointment";
import { useTurnosRealtime } from "@/shared/realtime/useTurnosRealtime";

/**
 * Vista de calendario de turnos para el administrador.
 *
 * Los turnos se leen del backend (`/turnos/por-fechas`) y se renderizan en
 * una grilla propia (sin librerías externas) con tres vistas: Mes, Semana y
 * Día. Cada turno se colorea según el médico asignado, lo que —junto al
 * filtro por médico— permite separar visualmente la agenda de cada
 * profesional. La sincronización con Google Calendar la resuelve n8n en el
 * backend; acá solo mostramos los turnos de la base.
 *
 * Al hacer clic en un turno se abre un modal de solo lectura con el detalle.
 */

type Vista = "mes" | "semana" | "dia";

// Paleta estable para colorear turnos por médico (color asignado por id).
const COLORES_MEDICO = [
  "#1e5b94", "#2e7d57", "#9a6b2e", "#8e44ad", "#c0392b",
  "#16a085", "#d35400", "#2980b9", "#c2185b", "#00838f",
];
const colorMedico = (id?: number | null) =>
  COLORES_MEDICO[((id ?? 0) % COLORES_MEDICO.length + COLORES_MEDICO.length) % COLORES_MEDICO.length];

const DOW = ["Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"];
const MESES = [
  "enero", "febrero", "marzo", "abril", "mayo", "junio",
  "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
];

// --- Utilidades de fecha (Date local, sin corrimientos de zona horaria) ---
const pad = (n: number) => String(n).padStart(2, "0");
const toISO = (d: Date) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
const fromISO = (iso: string) => {
  const [y, m, d] = iso.split("-").map(Number);
  return new Date(y, m - 1, d);
};
const addDays = (d: Date, n: number) => {
  const x = new Date(d);
  x.setDate(x.getDate() + n);
  return x;
};
const addMonths = (d: Date, n: number) => {
  const x = new Date(d);
  x.setMonth(x.getMonth() + n);
  return x;
};
// Lunes como primer día de la semana.
const startOfWeek = (d: Date) => {
  const x = new Date(d);
  const dow = (x.getDay() + 6) % 7;
  x.setDate(x.getDate() - dow);
  return x;
};
const startOfMonth = (d: Date) => new Date(d.getFullYear(), d.getMonth(), 1);
const endOfMonth = (d: Date) => new Date(d.getFullYear(), d.getMonth() + 1, 0);

const MAX_EVENTOS_CELDA = 3; // en vista mes, cuántos chips antes del "+N más"

export function AdminCalendarPage() {
  const [vista, setVista] = useState<Vista>("mes");
  const [ancla, setAncla] = useState<string>(hoyISO());
  const [medicoFilter, setMedicoFilter] = useState<string>("");
  const [detalle, setDetalle] = useState<Turno | null>(null);

  // Rango visible y días a renderizar, según la vista y la fecha ancla.
  const { rangeStart, rangeEnd, days } = useMemo(() => {
    const a = fromISO(ancla);
    if (vista === "dia") {
      return { rangeStart: toISO(a), rangeEnd: toISO(a), days: [a] };
    }
    if (vista === "semana") {
      const s = startOfWeek(a);
      const arr = Array.from({ length: 7 }, (_, i) => addDays(s, i));
      return { rangeStart: toISO(arr[0]), rangeEnd: toISO(arr[6]), days: arr };
    }
    // mes: grilla completa (semanas Lun-Dom que contienen el mes)
    const gridStart = startOfWeek(startOfMonth(a));
    const gridEnd = addDays(startOfWeek(endOfMonth(a)), 6);
    const arr: Date[] = [];
    for (let d = new Date(gridStart); d <= gridEnd; d = addDays(d, 1)) {
      arr.push(new Date(d));
    }
    return { rangeStart: toISO(gridStart), rangeEnd: toISO(gridEnd), days: arr };
  }, [vista, ancla]);

  const turnos = useAsync<Turno[]>(
    () => turnosApi.porFechas(rangeStart, rangeEnd),
    [rangeStart, rangeEnd],
  );
  const medicos = useAsync<Medico[]>(() => medicosApi.listar(), []);
  const pacientes = useAsync<Paciente[]>(() => pacientesApi.listar(), []);

  // Tiempo real: recargamos el rango visible cuando cambian los turnos.
  useTurnosRealtime(() => turnos.reload());

  const medicoNombre = (id?: number | null) => {
    const m = medicos.data?.find((x) => x.id === id);
    return m ? `Dr/a. ${m.nombre} ${m.apellido}` : "—";
  };
  const pacienteNombre = (id?: number | null) => {
    const p = pacientes.data?.find((x) => x.id === id);
    return p ? `${p.nombre} ${p.apellido}` : "—";
  };

  // Turnos filtrados por médico (el filtro "" = todos).
  const turnosVisibles = useMemo(
    () =>
      (turnos.data ?? []).filter((t) =>
        medicoFilter ? String(t.medicoId) === medicoFilter : true,
      ),
    [turnos.data, medicoFilter],
  );

  // Índice por fecha ISO -> turnos del día, ordenados por hora.
  const porDia = useMemo(() => {
    const map = new Map<string, Turno[]>();
    for (const t of turnosVisibles) {
      const arr = map.get(t.fecha) ?? [];
      arr.push(t);
      map.set(t.fecha, arr);
    }
    for (const arr of map.values()) arr.sort((a, b) => a.hora.localeCompare(b.hora));
    return map;
  }, [turnosVisibles]);

  // Médicos presentes en el rango visible (para la leyenda de colores).
  const medicosEnRango = useMemo(() => {
    const ids = new Set<number>();
    for (const t of turnosVisibles) if (t.medicoId != null) ids.add(t.medicoId);
    return [...ids];
  }, [turnosVisibles]);

  // Navegación anterior/siguiente según la vista activa.
  const navegar = (dir: -1 | 1) => {
    const a = fromISO(ancla);
    if (vista === "dia") setAncla(toISO(addDays(a, dir)));
    else if (vista === "semana") setAncla(toISO(addDays(a, dir * 7)));
    else setAncla(toISO(addMonths(a, dir)));
  };

  const anclaDate = fromISO(ancla);
  const hoy = hoyISO();

  const titulo = useMemo(() => {
    if (vista === "dia") return formatFechaLarga(ancla);
    if (vista === "semana") {
      const s = startOfWeek(anclaDate);
      const e = addDays(s, 6);
      const mismoMes = s.getMonth() === e.getMonth();
      return mismoMes
        ? `${s.getDate()} – ${e.getDate()} ${MESES[e.getMonth()]} ${e.getFullYear()}`
        : `${s.getDate()} ${MESES[s.getMonth()]} – ${e.getDate()} ${MESES[e.getMonth()]} ${e.getFullYear()}`;
    }
    return `${MESES[anclaDate.getMonth()]} ${anclaDate.getFullYear()}`;
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [vista, ancla]);

  const loading = turnos.loading || medicos.loading || pacientes.loading;

  // Abre el detalle de un turno y (opcional) fija el día seleccionado.
  const abrirDetalle = (t: Turno) => setDetalle(t);
  const irADia = (iso: string) => {
    setAncla(iso);
    setVista("dia");
  };

  return (
    <>
      <div className="page-head row-between">
        <div>
          <h2>Calendario de Turnos</h2>
          <p>Visualizá la agenda del centro por mes, semana o día.</p>
        </div>
      </div>

      <div className="card card-pad">
        {/* Barra de herramientas: navegación, vistas y filtro por médico */}
        <div className="cal-toolbar">
          <div className="cal-nav">
            <button className="cal-nav-btn" title="Anterior" onClick={() => navegar(-1)}>
              <IconChevronLeft size={18} />
            </button>
            <button className="cal-nav-btn" title="Siguiente" onClick={() => navegar(1)}>
              <IconChevronRight size={18} />
            </button>
          </div>
          <button className="btn btn-ghost btn-sm" onClick={() => setAncla(hoy)}>
            Hoy
          </button>
          <span className="cal-title">{titulo}</span>

          <span className="spacer" />

          <div className="pill-tabs">
            {(["mes", "semana", "dia"] as Vista[]).map((v) => (
              <button
                key={v}
                className={`pill-tab ${vista === v ? "active" : ""}`}
                onClick={() => setVista(v)}
              >
                {v === "mes" ? "Mes" : v === "semana" ? "Semana" : "Día"}
              </button>
            ))}
          </div>

          <Select
            value={medicoFilter}
            onChange={(e) => setMedicoFilter(e.target.value)}
            style={{ maxWidth: 240 }}
          >
            <option value="">Todos los médicos</option>
            {(medicos.data ?? []).map((m) => (
              <option key={m.id} value={m.id}>
                Dr/a. {m.nombre} {m.apellido}
              </option>
            ))}
          </Select>
        </div>

        {loading ? (
          <Loading />
        ) : (
          <>
            {vista === "mes" && (
              <VistaMes
                days={days}
                mesActual={anclaDate.getMonth()}
                hoy={hoy}
                porDia={porDia}
                pacienteNombre={pacienteNombre}
                onEvento={abrirDetalle}
                onDia={irADia}
              />
            )}
            {vista === "semana" && (
              <VistaSemana
                days={days}
                hoy={hoy}
                porDia={porDia}
                pacienteNombre={pacienteNombre}
                onEvento={abrirDetalle}
                onDia={irADia}
              />
            )}
            {vista === "dia" && (
              <VistaDia
                dia={ancla}
                turnos={porDia.get(ancla) ?? []}
                pacienteNombre={pacienteNombre}
                medicoNombre={medicoNombre}
                onEvento={abrirDetalle}
              />
            )}

            {/* Leyenda de colores por médico (según lo visible) */}
            {medicosEnRango.length > 0 && (
              <div className="cal-legend">
                <span className="font-semibold">Médicos:</span>
                {medicosEnRango.map((id) => (
                  <span key={id} className="cal-legend-item">
                    <span className="cal-dot" style={{ background: colorMedico(id) }} />
                    {medicoNombre(id)}
                  </span>
                ))}
              </div>
            )}
          </>
        )}
      </div>

      {detalle && (
        <DetalleTurnoModal
          turno={detalle}
          pacienteNombre={pacienteNombre}
          medicoNombre={medicoNombre}
          onClose={() => setDetalle(null)}
        />
      )}
    </>
  );
}

/* ---------------------------- Vista Mes ---------------------------- */
function VistaMes({
  days,
  mesActual,
  hoy,
  porDia,
  pacienteNombre,
  onEvento,
  onDia,
}: {
  days: Date[];
  mesActual: number;
  hoy: string;
  porDia: Map<string, Turno[]>;
  pacienteNombre: (id?: number | null) => string;
  onEvento: (t: Turno) => void;
  onDia: (iso: string) => void;
}) {
  return (
    <div className="cal-grid">
      {DOW.map((d) => (
        <div key={d} className="cal-dow">{d}</div>
      ))}
      {days.map((d) => {
        const iso = toISO(d);
        const delMes = d.getMonth() === mesActual;
        const esHoy = iso === hoy;
        const lista = porDia.get(iso) ?? [];
        const extra = lista.length - MAX_EVENTOS_CELDA;
        return (
          <div
            key={iso}
            className={`cal-cell ${delMes ? "" : "cal-cell-out"} ${esHoy ? "cal-today" : ""}`}
          >
            <button className="cal-daynum" onClick={() => onDia(iso)} title="Ver día">
              {d.getDate()}
            </button>
            {lista.slice(0, MAX_EVENTOS_CELDA).map((t) => (
              <EventoChip
                key={t.id}
                turno={t}
                label={pacienteNombre(t.pacienteId)}
                onClick={() => onEvento(t)}
              />
            ))}
            {extra > 0 && (
              <button className="cal-more" onClick={() => onDia(iso)}>
                +{extra} más
              </button>
            )}
          </div>
        );
      })}
    </div>
  );
}

/* --------------------------- Vista Semana --------------------------- */
function VistaSemana({
  days,
  hoy,
  porDia,
  pacienteNombre,
  onEvento,
  onDia,
}: {
  days: Date[];
  hoy: string;
  porDia: Map<string, Turno[]>;
  pacienteNombre: (id?: number | null) => string;
  onEvento: (t: Turno) => void;
  onDia: (iso: string) => void;
}) {
  return (
    <div className="cal-week">
      {days.map((d, i) => {
        const iso = toISO(d);
        const esHoy = iso === hoy;
        const lista = porDia.get(iso) ?? [];
        return (
          <div key={iso} className={`cal-week-col ${esHoy ? "cal-today" : ""}`}>
            <div className="cal-week-head">
              <span className="cal-week-dow">{DOW[i]}</span>
              <button
                className="cal-week-num"
                onClick={() => onDia(iso)}
                title="Ver día"
              >
                {d.getDate()}
              </button>
            </div>
            {lista.length === 0 ? (
              <span className="px-1 text-[12px] text-text-faint">—</span>
            ) : (
              lista.map((t) => (
                <EventoChip
                  key={t.id}
                  turno={t}
                  label={pacienteNombre(t.pacienteId)}
                  onClick={() => onEvento(t)}
                />
              ))
            )}
          </div>
        );
      })}
    </div>
  );
}

/* ---------------------------- Vista Día ---------------------------- */
function VistaDia({
  dia,
  turnos,
  pacienteNombre,
  medicoNombre,
  onEvento,
}: {
  dia: string;
  turnos: Turno[];
  pacienteNombre: (id?: number | null) => string;
  medicoNombre: (id?: number | null) => string;
  onEvento: (t: Turno) => void;
}) {
  if (turnos.length === 0) {
    return (
      <EmptyState
        icon={<IconCalendar size={42} />}
        title="No hay turnos para este día"
        hint={formatFechaLarga(dia)}
      />
    );
  }
  return (
    <div className="cal-day-list">
      {turnos.map((t) => {
        const cancelado = t.estadoTurno === "CANCELADO" || t.estadoTurno === "AUSENTE";
        return (
          <div
            key={t.id}
            className="cal-day-item"
            style={{ borderLeftColor: colorMedico(t.medicoId) }}
            onClick={() => onEvento(t)}
          >
            <span className="cal-day-time">{formatHora(t.hora)}</span>
            <div className="min-w-0 flex-1">
              <strong className={cancelado ? "text-text-faint line-through" : ""}>
                {pacienteNombre(t.pacienteId)}
              </strong>
              <div className="text-[13px] text-text-muted">
                {medicoNombre(t.medicoId)} · {tipoTurnoLabel[t.tipoTurno]}
              </div>
            </div>
            <Badge className={estadoTurnoBadge[t.estadoTurno ?? "PENDIENTE"]}>
              {estadoTurnoLabel[t.estadoTurno ?? "PENDIENTE"]}
            </Badge>
          </div>
        );
      })}
    </div>
  );
}

/* --------------------------- Evento (chip) --------------------------- */
function EventoChip({
  turno,
  label,
  onClick,
}: {
  turno: Turno;
  label: string;
  onClick: () => void;
}) {
  const cancelado = turno.estadoTurno === "CANCELADO" || turno.estadoTurno === "AUSENTE";
  return (
    <button
      className={`cal-event ${cancelado ? "cal-event-cancel" : ""}`}
      style={{ borderLeftColor: colorMedico(turno.medicoId) }}
      onClick={onClick}
      title={`${formatHora(turno.hora)} · ${label}`}
    >
      <span className="cal-event-time">{formatHora(turno.hora)}</span>
      <span className="cal-event-label">{label}</span>
    </button>
  );
}

/* ----------------------- Modal de detalle ----------------------- */
function DetalleTurnoModal({
  turno,
  pacienteNombre,
  medicoNombre,
  onClose,
}: {
  turno: Turno;
  pacienteNombre: (id?: number | null) => string;
  medicoNombre: (id?: number | null) => string;
  onClose: () => void;
}) {
  return (
    <Modal
      title="Detalle del turno"
      onClose={onClose}
      footer={
        <button className="btn btn-ghost" onClick={onClose}>
          Cerrar
        </button>
      }
    >
      <div className="info-row">
        <span className="k">Fecha</span>
        <span className="v capitalize">{formatFechaLarga(turno.fecha)}</span>
      </div>
      <div className="info-row">
        <span className="k">Hora</span>
        <span className="v mono">{formatHora(turno.hora)}</span>
      </div>
      <div className="info-row">
        <span className="k">Duración</span>
        <span className="v">{turno.duracionTurno ? `${turno.duracionTurno} min` : "—"}</span>
      </div>
      <div className="info-row">
        <span className="k">Paciente</span>
        <span className="v">{pacienteNombre(turno.pacienteId)}</span>
      </div>
      <div className="info-row">
        <span className="k">Médico</span>
        <span className="v">
          <span
            className="cal-dot mr-1.5"
            style={{ background: colorMedico(turno.medicoId) }}
          />
          {medicoNombre(turno.medicoId)}
        </span>
      </div>
      <div className="info-row">
        <span className="k">Tipo</span>
        <span className="v">{tipoTurnoLabel[turno.tipoTurno]}</span>
      </div>
      <div className="info-row">
        <span className="k">Estado</span>
        <span className="v">
          <Badge className={estadoTurnoBadge[turno.estadoTurno ?? "PENDIENTE"]}>
            {estadoTurnoLabel[turno.estadoTurno ?? "PENDIENTE"]}
          </Badge>
        </span>
      </div>
      {turno.descripcion && (
        <div className="info-row">
          <span className="k">Motivo</span>
          <span className="v">{turno.descripcion}</span>
        </div>
      )}
    </Modal>
  );
}
