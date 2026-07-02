import { useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Line,
  LineChart,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import { Badge, EmptyState, Loading } from "@/shared/ui";
import {
  IconArrowRight,
  IconCalendar,
  IconChart,
  IconStethoscope,
  IconUsers,
} from "@/shared/ui/icons";
import {
  useAsync,
  formatFecha,
  formatHora,
  formatMoneda,
  hoyISO,
  sumarDiasISO,
} from "@/shared/lib";
import { pacientesApi, type Paciente } from "@/entities/patient";
import {
  medicosApi,
  type Medico,
  type ProfesionalDemandado,
} from "@/entities/doctor";
import {
  turnosApi,
  estadoTurnoBadge,
  estadoTurnoLabel,
  tipoTurnoLabel,
  type PicoHorario,
  type Turno,
  type TurnosPorDia,
  type TurnosPorEspecialidad,
} from "@/entities/appointment";

/**
 * Dashboard del portal de administración.
 *
 * Visión global del centro: KPIs principales (turnos del día, ausentismo,
 * pacientes, médicos, ingresos del período) y un grupo de gráficos con
 * Recharts (línea de turnos por día, donut por especialidad, barras de
 * picos horarios y barra de profesionales más demandados). El período
 * se elige con un selector de 7 / 30 / 90 días y todas las cargas se
 * disparan en paralelo con `useAsync`.
 */
// Paleta para el chart de especialidades (deriva del primary).
const PIE_COLORS = ["#1e5b94", "#2f80c7", "#5fa3d8", "#9bc5e8", "#cbe1f3", "#163a5a"];

type Period = 7 | 30 | 90;

export function AdminDashboardPage() {
  const hoy = hoyISO();
  const [period, setPeriod] = useState<Period>(30);
  const desde = useMemo(() => sumarDiasISO(hoy, -period), [hoy, period]);

  const turnosHoy = useAsync<Turno[]>(() => turnosApi.porFechas(hoy, hoy), [hoy]);
  const ausentismo = useAsync<number>(
    () => turnosApi.ausentismo(desde, hoy).catch(() => 0),
    [desde, hoy],
  );
  const demandados = useAsync<ProfesionalDemandado[]>(
    () => turnosApi.profesionalesDemandados(5).catch(() => []),
    [],
  );
  const pacientes = useAsync<Paciente[]>(() => pacientesApi.listar(), []);
  const medicos = useAsync<Medico[]>(() => medicosApi.listar(), []);

  // KPIs nuevos vía Recharts.
  const porDia = useAsync<TurnosPorDia[]>(
    () => turnosApi.turnosPorDia(desde, hoy).catch(() => []),
    [desde, hoy],
  );
  const porEspecialidad = useAsync<TurnosPorEspecialidad[]>(
    () => turnosApi.turnosPorEspecialidad(desde, hoy).catch(() => []),
    [desde, hoy],
  );
  const ingresos = useAsync<number>(
    () => turnosApi.ingresos(desde, hoy).catch(() => 0),
    [desde, hoy],
  );
  const picos = useAsync<PicoHorario[]>(
    () => turnosApi.picosHorarios(desde, hoy).catch(() => []),
    [desde, hoy],
  );

  const agendaHoy = (turnosHoy.data ?? []).slice().sort((a, b) => a.hora.localeCompare(b.hora));
  const maxTurnos = Math.max(1, ...(demandados.data ?? []).map((d) => Number(d.cantidadTurnos)));

  // Adaptamos los datos para Recharts (etiquetas cortas en X).
  const porDiaChart = (porDia.data ?? []).map((d) => ({
    fecha: formatFecha(d.fecha),
    cantidad: Number(d.cantidad),
  }));
  const porEspecialidadChart = (porEspecialidad.data ?? []).map((d) => ({
    name: d.especializacion,
    value: Number(d.cantidad),
  }));
  const picosChart = (picos.data ?? []).map((p) => ({
    hora: `${String(p.hora).padStart(2, "0")}h`,
    cantidad: Number(p.cantidad),
  }));

  return (
    <>
      <div className="page-head row-between">
        <div>
          <h2>Panel de Administración</h2>
          <p>Visión general de la operación del centro cardiológico.</p>
        </div>
        <PeriodPicker value={period} onChange={setPeriod} />
      </div>

      <div className="grid grid-metrics">
        <Metric label="Turnos hoy" value={turnosHoy.loading ? "…" : String(agendaHoy.length)} sub="Agenda del día" icon={<IconCalendar size={20} />} />
        <Metric
          label={`Ausentismo (${period}d)`}
          value={ausentismo.loading ? "…" : `${(ausentismo.data ?? 0).toFixed(1)}%`}
          sub="Turnos marcados como ausente"
          icon={<IconChart size={20} />}
        />
        <Metric label="Pacientes" value={pacientes.loading ? "…" : String(pacientes.data?.length ?? 0)} sub="Registrados en el sistema" icon={<IconUsers size={20} />} />
        <Metric label="Médicos" value={medicos.loading ? "…" : String(medicos.data?.length ?? 0)} sub="Profesionales activos" icon={<IconStethoscope size={20} />} />
        <Metric
          label={`Ingresos (${period}d)`}
          value={ingresos.loading ? "…" : formatMoneda(ingresos.data ?? 0)}
          sub="Suma de pagos aprobados"
          icon={<IconChart size={20} />}
        />
      </div>

      <div className="grid mt-[18px] [grid-template-columns:minmax(0,1.4fr)_minmax(280px,1fr)]">
        {/* Línea: turnos por día */}
        <div className="card card-pad">
          <div className="card-header">
            <h3 className="card-title"><IconChart size={20} /> Turnos por día</h3>
            <span className="text-sm text-muted">Últimos {period} días</span>
          </div>
          <ChartWrap loading={porDia.loading} empty={porDiaChart.length === 0}>
            <LineChart data={porDiaChart} margin={{ top: 5, right: 16, bottom: 0, left: -10 }}>
              <CartesianGrid stroke="var(--border)" strokeDasharray="3 3" />
              <XAxis dataKey="fecha" stroke="var(--text-muted)" fontSize={11} tickMargin={6} />
              <YAxis allowDecimals={false} stroke="var(--text-muted)" fontSize={11} />
              <Tooltip contentStyle={tooltipStyle} />
              <Line
                type="monotone"
                dataKey="cantidad"
                stroke="var(--primary)"
                strokeWidth={2.5}
                dot={{ r: 3, fill: "var(--primary)" }}
                activeDot={{ r: 5 }}
              />
            </LineChart>
          </ChartWrap>
        </div>

        {/* Donut: turnos por especialidad */}
        <div className="card card-pad">
          <h3 className="card-title mb-4"><IconStethoscope size={20} /> Por especialidad</h3>
          <ChartWrap loading={porEspecialidad.loading} empty={porEspecialidadChart.length === 0} height={260}>
            <PieChart>
              <Pie
                data={porEspecialidadChart}
                dataKey="value"
                nameKey="name"
                innerRadius={45}
                outerRadius={80}
                paddingAngle={2}
              >
                {porEspecialidadChart.map((_, i) => (
                  <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
                ))}
              </Pie>
              <Tooltip contentStyle={tooltipStyle} />
              <Legend wrapperStyle={{ fontSize: 12 }} />
            </PieChart>
          </ChartWrap>
        </div>
      </div>

      <div className="grid mt-[18px] [grid-template-columns:minmax(0,1fr)_minmax(280px,1fr)]">
        {/* Barras: picos horarios */}
        <div className="card card-pad">
          <h3 className="card-title mb-4"><IconChart size={20} /> Picos horarios</h3>
          <ChartWrap loading={picos.loading} empty={picosChart.length === 0}>
            <BarChart data={picosChart} margin={{ top: 5, right: 16, bottom: 0, left: -10 }}>
              <CartesianGrid stroke="var(--border)" strokeDasharray="3 3" />
              <XAxis dataKey="hora" stroke="var(--text-muted)" fontSize={11} />
              <YAxis allowDecimals={false} stroke="var(--text-muted)" fontSize={11} />
              <Tooltip contentStyle={tooltipStyle} />
              <Bar dataKey="cantidad" fill="var(--primary)" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ChartWrap>
        </div>

        {/* Profesionales más demandados */}
        <div className="card card-pad">
          <h3 className="card-title mb-4"><IconChart size={20} /> Profesionales más demandados</h3>
          {demandados.loading ? (
            <Loading />
          ) : (demandados.data ?? []).length === 0 ? (
            <EmptyState icon={<IconStethoscope size={38} />} title="Sin datos suficientes" />
          ) : (
            <div className="stack !gap-3.5">
              {demandados.data?.map((d) => (
                <div key={d.medicoId}>
                  <div className="row-between mb-[5px]">
                    <strong className="text-sm">Dr/a. {d.nombre} {d.apellido}</strong>
                    <span className="text-sm text-muted">{d.cantidadTurnos} turnos</span>
                  </div>
                  <div className="metric-bar">
                    <span style={{ width: `${(Number(d.cantidadTurnos) / maxTurnos) * 100}%` }} />
                  </div>
                  <div className="mt-[3px] text-sm text-muted">{d.especializacion}</div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Agenda de hoy */}
      <div className="card card-pad mt-[18px]">
        <div className="card-header">
          <h3 className="card-title"><IconCalendar size={20} /> Turnos de hoy</h3>
          <Link to="/admin/turnos" className="btn btn-ghost btn-sm">Gestionar <IconArrowRight size={15} /></Link>
        </div>
        {turnosHoy.loading ? (
          <Loading />
        ) : agendaHoy.length === 0 ? (
          <EmptyState icon={<IconCalendar size={38} />} title="No hay turnos para hoy" />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr><th>Hora</th><th>Motivo</th><th>Tipo</th><th>Estado</th></tr>
              </thead>
              <tbody>
                {agendaHoy.slice(0, 8).map((t) => (
                  <tr key={t.id}>
                    <td className="td-strong mono">{formatHora(t.hora)}</td>
                    <td>{t.descripcion || "Consulta"}</td>
                    <td>{tipoTurnoLabel[t.tipoTurno]}</td>
                    <td>
                      <Badge className={estadoTurnoBadge[t.estadoTurno ?? "PENDIENTE"]}>
                        {estadoTurnoLabel[t.estadoTurno ?? "PENDIENTE"]}
                      </Badge>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  );
}

const tooltipStyle: React.CSSProperties = {
  background: "var(--surface)",
  border: "1px solid var(--border)",
  borderRadius: 8,
  fontSize: 13,
  boxShadow: "var(--shadow-sm)",
};

function PeriodPicker({ value, onChange }: { value: Period; onChange: (p: Period) => void }) {
  return (
    <div className="pill-tabs">
      {([7, 30, 90] as Period[]).map((p) => (
        <button
          key={p}
          type="button"
          className={`pill-tab ${value === p ? "active" : ""}`}
          onClick={() => onChange(p)}
        >
          {p} días
        </button>
      ))}
    </div>
  );
}

function ChartWrap({
  loading,
  empty,
  height = 240,
  children,
}: {
  loading: boolean;
  empty: boolean;
  height?: number;
  children: React.ReactElement;
}) {
  if (loading) return <Loading />;
  if (empty)
    return (
      <div className="py-10 text-center text-sm text-muted">Sin datos para el período</div>
    );
  return (
    <div style={{ width: "100%", height }}>
      <ResponsiveContainer>{children}</ResponsiveContainer>
    </div>
  );
}

function Metric({ label, value, sub, icon }: { label: string; value: string; sub: string; icon: React.ReactNode }) {
  return (
    <div className="card metric">
      <div className="row-between">
        <div className="metric-label">{label}</div>
        <span className="text-primary">{icon}</span>
      </div>
      <div className="metric-value">{value}</div>
      <div className="metric-sub">{sub}</div>
    </div>
  );
}
