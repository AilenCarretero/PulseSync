import { useMemo, useState } from "react";
import { useAuth } from "@/features/auth/session";
import { ClinicalNoteForm } from "@/features/create-clinical-note";
import { Badge, EmptyState, Loading } from "@/shared/ui";
import { IconCalendar, IconStethoscope } from "@/shared/ui/icons";
import {
  useAsync,
  formatFechaLarga,
  formatHora,
  hoyISO,
} from "@/shared/lib";
import { pacientesApi, type Paciente } from "@/entities/patient";
import {
  turnosApi,
  estadoTurnoBadge,
  estadoTurnoLabel,
  type Turno,
} from "@/entities/appointment";
import {
  historiasApi,
  type HistoriaClinica,
} from "@/entities/clinical-history";
import type { Estudio } from "@/entities/study";
import type { Informe } from "@/entities/report";
import { PatientChartPage } from "@/pages/doctor/patient-chart";

/**
 * Dashboard del portal médico.
 *
 * Es la pantalla de trabajo del día: a la izquierda lista los turnos de
 * hoy ordenados por hora, al centro muestra la ficha clínica del paciente
 * seleccionado y a la derecha el formulario para cargar una nueva
 * nota/estudio en su historia clínica. Al elegir un turno de la agenda
 * se actualizan tanto la ficha como el panel de carga.
 */
export function DoctorDashboardPage() {
  const { user } = useAuth();
  const medicoId = user?.medicoId ?? 0;
  const hoy = hoyISO();

  const turnos = useAsync<Turno[]>(
    async () => (await turnosApi.porFechas(hoy, hoy)).filter((t) => t.medicoId === medicoId),
    [medicoId, hoy],
  );
  const pacientes = useAsync<Paciente[]>(() => pacientesApi.listar(), []);

  const [selectedPacienteId, setSelectedPacienteId] = useState<number | null>(null);

  const agenda = useMemo(
    () => (turnos.data ?? []).slice().sort((a, b) => a.hora.localeCompare(b.hora)),
    [turnos.data],
  );

  // Selección efectiva: la elegida o el primer turno del día.
  const activePacienteId = selectedPacienteId ?? agenda[0]?.pacienteId ?? null;

  const pacienteNombre = (id?: number | null) => {
    const p = pacientes.data?.find((x) => x.id === id);
    return p ? `${p.nombre} ${p.apellido}` : "Paciente";
  };

  const chart = useAsync(async () => {
    if (!activePacienteId) return null;
    const paciente = await pacientesApi.buscarPorId(activePacienteId);
    const historia = await historiasApi.porPaciente(activePacienteId).catch(() => null);
    let estudios: Estudio[] = [];
    let informes: Informe[] = [];
    if (historia?.id) {
      [estudios, informes] = await Promise.all([
        historiasApi.estudios(historia.id),
        historiasApi.informes(historia.id),
      ]);
    }
    return { paciente, historia: historia as HistoriaClinica | null, estudios, informes };
  }, [activePacienteId]);

  return (
    <>
      <div className="page-head">
        <h2>Hola, Dr/a. {user?.apellido || user?.nombre || ""}</h2>
        <p>{formatFechaLarga(hoy)} · {agenda.length} turnos para hoy.</p>
      </div>

      <div className="grid items-start grid-cols-1 xl:[grid-template-columns:minmax(260px,300px)_minmax(0,1fr)_minmax(280px,330px)]">
        {/* Agenda del día */}
        <div className="card card-pad">
          <h3 className="card-title mb-3.5"><IconCalendar size={20} /> Pacientes del día</h3>
          {turnos.loading ? (
            <Loading />
          ) : agenda.length === 0 ? (
            <EmptyState icon={<IconCalendar size={38} />} title="No tenés turnos hoy" />
          ) : (
            <div className="agenda-list">
              {agenda.map((t) => (
                <div
                  key={t.id}
                  className={`agenda-item ${activePacienteId === t.pacienteId ? "selected" : ""}`}
                  onClick={() => setSelectedPacienteId(t.pacienteId ?? null)}
                >
                  <div className="agenda-time">{formatHora(t.hora)}</div>
                  <div className="agenda-main">
                    <strong>{pacienteNombre(t.pacienteId)}</strong>
                    <span>{t.descripcion || "Consulta"}</span>
                  </div>
                  <Badge className={estadoTurnoBadge[t.estadoTurno ?? "PENDIENTE"]}>
                    {estadoTurnoLabel[t.estadoTurno ?? "PENDIENTE"]}
                  </Badge>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Ficha del paciente */}
        <div>
          {!activePacienteId ? (
            <div className="card card-pad">
              <EmptyState
                icon={<IconStethoscope size={42} />}
                title="Seleccioná un paciente"
                hint="Elegí un turno de la agenda para ver su ficha clínica."
              />
            </div>
          ) : chart.loading ? (
            <Loading />
          ) : chart.data ? (
            <PatientChartPage
              paciente={chart.data.paciente}
              historia={chart.data.historia}
              estudios={chart.data.estudios}
              informes={chart.data.informes}
            />
          ) : null}
        </div>

        {/* Panel de carga */}
        <div>
          {activePacienteId && chart.data && (
            <ClinicalNoteForm
              pacienteId={activePacienteId}
              historiaId={chart.data.historia?.id ?? null}
              onSaved={() => chart.reload()}
            />
          )}
        </div>
      </div>
    </>
  );
}
