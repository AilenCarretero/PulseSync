import { useMemo, useState } from "react";
import { ClinicalNoteForm } from "@/features/create-clinical-note";
import { EmptyState, Loading, TextInput } from "@/shared/ui";
import { IconUsers } from "@/shared/ui/icons";
import { useAsync, iniciales } from "@/shared/lib";
import { pacientesApi, type Paciente } from "@/entities/patient";
import {
  historiasApi,
  type HistoriaClinica,
} from "@/entities/clinical-history";
import type { Estudio } from "@/entities/study";
import type { Informe } from "@/entities/report";
import { PatientChartPage } from "@/pages/doctor/patient-chart";

/**
 * Pantalla "Pacientes" del médico.
 *
 * Permite buscar a cualquier paciente del centro (no sólo los del día)
 * usando el campo del topbar, ver su ficha clínica completa y cargar
 * un nuevo registro en su historia. El layout reutiliza el del
 * dashboard: lista a la izquierda, ficha al centro, formulario a la derecha.
 */
export function DoctorPatientsPage() {
  const pacientes = useAsync<Paciente[]>(() => pacientesApi.listar(), []);
  const [query, setQuery] = useState("");
  const [selected, setSelected] = useState<number | null>(null);

  const filtrados = useMemo(() => {
    const q = query.trim().toLowerCase();
    const list = pacientes.data ?? [];
    if (!q) return list;
    return list.filter((p) =>
      `${p.nombre} ${p.apellido} ${p.dni}`.toLowerCase().includes(q),
    );
  }, [pacientes.data, query]);

  const chart = useAsync(async () => {
    if (!selected) return null;
    const paciente = await pacientesApi.buscarPorId(selected);
    const historia = await historiasApi.porPaciente(selected).catch(() => null);
    let estudios: Estudio[] = [];
    let informes: Informe[] = [];
    if (historia?.id) {
      [estudios, informes] = await Promise.all([
        historiasApi.estudios(historia.id),
        historiasApi.informes(historia.id),
      ]);
    }
    return { paciente, historia: historia as HistoriaClinica | null, estudios, informes };
  }, [selected]);

  return (
    <>
      <div className="page-head">
        <h2>Pacientes</h2>
        <p>Consultá la ficha clínica de cualquier paciente y cargá nuevos registros.</p>
      </div>

      <div className="grid items-start grid-cols-1 xl:[grid-template-columns:minmax(260px,320px)_minmax(0,1fr)_minmax(280px,330px)]">
        <div className="card card-pad">
          <div className="mb-3.5">
            <TextInput
              placeholder="Buscar por nombre o DNI…"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
          </div>
          {pacientes.loading ? (
            <Loading />
          ) : filtrados.length === 0 ? (
            <EmptyState icon={<IconUsers size={38} />} title="Sin pacientes" />
          ) : (
            <div className="agenda-list">
              {filtrados.map((p) => (
                <div
                  key={p.id}
                  className={`agenda-item ${selected === p.id ? "selected" : ""}`}
                  onClick={() => setSelected(p.id ?? null)}
                >
                  <span className="avatar h-9 w-9 text-[13px]">
                    {iniciales(p.nombre, p.apellido)}
                  </span>
                  <div className="agenda-main">
                    <strong>{p.nombre} {p.apellido}</strong>
                    <span>DNI {p.dni}</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div>
          {!selected ? (
            <div className="card card-pad">
              <EmptyState icon={<IconUsers size={42} />} title="Seleccioná un paciente" hint="Elegí un paciente de la lista para ver su ficha." />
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

        <div>
          {selected && chart.data && (
            <ClinicalNoteForm
              pacienteId={selected}
              historiaId={chart.data.historia?.id ?? null}
              onSaved={() => chart.reload()}
            />
          )}
        </div>
      </div>
    </>
  );
}
