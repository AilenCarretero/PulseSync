import { Link } from "react-router-dom";
import { useAuth } from "@/features/auth/session";
import { Badge, EmptyState, Loading } from "@/shared/ui";
import {
  IconCalendar,
  IconHeart,
  IconPulse,
  IconRecords,
  IconArrowRight,
} from "@/shared/ui/icons";
import { useAsync, esFuturo, formatFechaLarga, formatHora, formatFecha } from "@/shared/lib";
import {
  turnosApi,
  estadoTurnoBadge,
  estadoTurnoLabel,
  tipoTurnoLabel,
  type Turno,
} from "@/entities/appointment";
import { medicosApi, type Medico } from "@/entities/doctor";
import { historiasApi } from "@/entities/clinical-history";
import { tipoEstudioLabel, type Estudio } from "@/entities/study";

/**
 * Dashboard del portal del paciente.
 *
 * Pantalla de bienvenida que centraliza la información clave: próximos
 * turnos (con foto del profesional y especialidad), último estudio
 * cargado en la historia clínica y accesos rápidos para sacar un turno
 * nuevo o ver la historia completa. Las cargas de datos se hacen en
 * paralelo con `useAsync`.
 */
export function PatientDashboardPage() {
  const { user } = useAuth();
  const pacienteId = user?.pacienteId ?? 0;

  const turnos = useAsync<Turno[]>(() => turnosApi.porPaciente(pacienteId), [pacienteId]);
  const medicos = useAsync<Medico[]>(() => medicosApi.listar(), []);
  const estudios = useAsync<Estudio[]>(async () => {
    const h = await historiasApi.porPaciente(pacienteId).catch(() => null);
    if (!h?.id) return [];
    return historiasApi.estudios(h.id);
  }, [pacienteId]);

  const medicoNombre = (id?: number | null) => {
    const m = medicos.data?.find((x) => x.id === id);
    return m ? `Dr/a. ${m.nombre} ${m.apellido}` : "Profesional asignado";
  };
  const medicoEspec = (id?: number | null) =>
    medicos.data?.find((x) => x.id === id)?.especializacion ?? "";

  const proximos = (turnos.data ?? [])
    .filter((t) => t.estadoTurno === "PENDIENTE" && esFuturo(t.fecha, t.hora))
    .sort((a, b) => (a.fecha + a.hora).localeCompare(b.fecha + b.hora));

  const ultimoEstudio = estudios.data?.[0];

  return (
    <>
      <div className="page-head">
        <h2>¡Hola, {user?.nombre || "paciente"}!</h2>
        <p>Bienvenido/a a tu portal de gestión cardiológica.</p>
      </div>

      <div className="grid [grid-template-columns:minmax(0,2fr)_minmax(260px,1fr)]">
        {/* Próximos turnos */}
        <div className="card card-pad">
          <div className="card-header">
            <h3 className="card-title"><IconCalendar size={20} /> Próximos turnos</h3>
            <Link to="/paciente/turnos" className="btn btn-primary btn-sm">+ Nuevo turno</Link>
          </div>

          {turnos.loading ? (
            <Loading />
          ) : proximos.length === 0 ? (
            <EmptyState icon={<IconCalendar size={40} />} title="No tenés turnos próximos" hint="Reservá uno desde 'Mis Turnos'." />
          ) : (
            <div className="grid grid-2">
              {proximos.slice(0, 4).map((t) => (
                <div className="appt-card" key={t.id}>
                  <div className="row-between">
                    <Badge className="badge-info">{tipoTurnoLabel[t.tipoTurno]}</Badge>
                    <Badge className={estadoTurnoBadge[t.estadoTurno ?? "PENDIENTE"]}>
                      {estadoTurnoLabel[t.estadoTurno ?? "PENDIENTE"]}
                    </Badge>
                  </div>
                  <div>
                    <div className="appt-when">{formatFechaLarga(t.fecha)}</div>
                    <div className="text-muted">{formatHora(t.hora)} hs · {t.descripcion || "Consulta"}</div>
                  </div>
                  <div className="appt-doc">
                    <span className="avatar h-9 w-9 text-[13px]">
                      {medicoNombre(t.medicoId).replace("Dr/a. ", "").split(" ").map((s) => s[0]).slice(0, 2).join("")}
                    </span>
                    <div>
                      <div className="appt-doc-name">{medicoNombre(t.medicoId)}</div>
                      <div className="appt-doc-spec">{medicoEspec(t.medicoId)}</div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Último reporte */}
        <div className="stack">
          <div className="card card-pad highlight-card">
            <div className="row-between">
              <div className="metric-label">Último estudio</div>
              <IconHeart size={26} className="opacity-60" />
            </div>
            {ultimoEstudio ? (
              <>
                <div className="metric-value mt-3 text-2xl">
                  {tipoEstudioLabel[ultimoEstudio.tipoEstudio]}
                </div>
                <div className="metric-sub">
                  {ultimoEstudio.observaciones || "Sin observaciones"} · {formatFecha(ultimoEstudio.fechaEstudio)}
                </div>
              </>
            ) : (
              <div className="metric-sub mt-3.5">Todavía no tenés estudios cargados.</div>
            )}
          </div>

          <div className="card card-pad">
            <h3 className="card-title mb-3.5"><IconPulse size={20} /> Atención rápida</h3>
            <Link to="/paciente/turnos" className="btn btn-secondary btn-block mb-2.5">
              Sacar un turno
            </Link>
            <Link to="/paciente/historia" className="btn btn-ghost btn-block">
              Ver mi historia clínica
            </Link>
          </div>
        </div>
      </div>

      {/* Historial clínico */}
      <div className="card card-pad mt-[18px]">
        <div className="card-header">
          <h3 className="card-title"><IconRecords size={20} /> Estudios recientes</h3>
          <Link to="/paciente/historia" className="btn btn-ghost btn-sm">Ver todo <IconArrowRight size={15} /></Link>
        </div>
        {estudios.loading ? (
          <Loading />
        ) : (estudios.data ?? []).length === 0 ? (
          <EmptyState icon={<IconRecords size={40} />} title="Sin estudios registrados todavía" />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Fecha</th>
                  <th>Estudio</th>
                  <th>Observaciones</th>
                  <th>Estado</th>
                </tr>
              </thead>
              <tbody>
                {(estudios.data ?? []).slice(0, 5).map((e) => (
                  <tr key={e.id}>
                    <td>{formatFecha(e.fechaEstudio)}</td>
                    <td className="td-strong">{tipoEstudioLabel[e.tipoEstudio]}</td>
                    <td className="text-muted">{e.observaciones || "—"}</td>
                    <td><Badge className="badge-success">Disponible</Badge></td>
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
