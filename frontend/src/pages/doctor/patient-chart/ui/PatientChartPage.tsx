import { useState } from "react";
import { ApiError } from "@/shared/api";
import { Badge, EmptyState, useToast } from "@/shared/ui";
import {
  IconDownload,
  IconFile,
  IconPulse,
  IconRecords,
} from "@/shared/ui/icons";
import {
  calcularEdad,
  descargarBlob,
  formatFecha,
  generoLabel,
} from "@/shared/lib";
import type { Paciente } from "@/entities/patient";
import type { HistoriaClinica } from "@/entities/clinical-history";
import {
  estudiosApi,
  tipoEstudioLabel,
  type Estudio,
} from "@/entities/study";
import type { Informe } from "@/entities/report";

/**
 * Ficha clínica del paciente (componente presentacional).
 *
 * Recibe paciente, historia, estudios e informes ya cargados por el
 * componente padre (dashboard o listado de pacientes del médico) y los
 * presenta en tres bloques: cabecera con datos personales y medidas,
 * antecedentes y medicación, y tabla de estudios con su informe asociado.
 *
 * También permite descargar el PDF de cada estudio. La única lógica
 * propia es justamente ese flujo de descarga.
 */
export function PatientChartPage({
  paciente,
  historia,
  estudios,
  informes,
}: {
  paciente: Paciente;
  historia: HistoriaClinica | null;
  estudios: Estudio[];
  informes: Informe[];
}) {
  const edad = calcularEdad(paciente.fechaNacimiento);
  const toast = useToast();
  const [descargando, setDescargando] = useState<number | null>(null);

  const descargar = async (e: Estudio) => {
    if (!e.id) return;
    setDescargando(e.id);
    try {
      const blob = await estudiosApi.descargarArchivo(e.id);
      descargarBlob(blob, `estudio-${e.id}-${e.tipoEstudio.toLowerCase()}.pdf`);
    } catch (err) {
      toast.error("No se pudo descargar", err instanceof ApiError ? err.message : undefined);
    } finally {
      setDescargando(null);
    }
  };

  return (
    <div className="stack">
      <div className="card card-pad">
        <div className="row items-start">
          <span className="avatar avatar-lg">
            {(paciente.nombre?.[0] ?? "") + (paciente.apellido?.[0] ?? "")}
          </span>
          <div className="flex-1">
            <h2 className="text-2xl">{paciente.nombre} {paciente.apellido}</h2>
            <p className="text-muted">
              DNI {paciente.dni}
              {edad != null ? ` · ${edad} años` : ""} · {generoLabel[paciente.genero]}
            </p>
          </div>
        </div>

        <hr className="divider" />

        <div className="grid grid-3">
          <div className="stat-tile">
            <div className="label">Peso</div>
            <div className="value">{paciente.peso != null ? paciente.peso : "—"} <small>kg</small></div>
          </div>
          <div className="stat-tile">
            <div className="label">Altura</div>
            <div className="value">{paciente.altura != null ? paciente.altura : "—"} <small>m</small></div>
          </div>
          <div className="stat-tile">
            <div className="label">Teléfono</div>
            <div className="value text-base">{paciente.telefono || "—"}</div>
          </div>
        </div>
      </div>

      <div className="card card-pad">
        <h3 className="card-title mb-3.5"><IconPulse size={20} /> Antecedentes y medicación</h3>
        <div className="info-row">
          <span className="k">Alergias</span>
          <span className="v">{paciente.alergias || "Ninguna conocida"}</span>
        </div>
        <div className="info-row">
          <span className="k">Medicación actual</span>
          <span className="v">{paciente.medicacion || "Ninguna registrada"}</span>
        </div>
        <div className="info-row">
          <span className="k">Observación general</span>
          <span className="v max-w-[380px]">{historia?.observacionGeneral || "—"}</span>
        </div>
      </div>

      <div className="card card-pad">
        <div className="card-header">
          <h3 className="card-title"><IconFile size={20} /> Estudios recientes</h3>
          <Badge className="badge-info">{estudios.length}</Badge>
        </div>
        {estudios.length === 0 ? (
          <EmptyState icon={<IconRecords size={38} />} title="Sin estudios en la historia clínica" />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Fecha</th>
                  <th>Estudio</th>
                  <th>Observaciones</th>
                  <th>Informe</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {estudios.map((e) => {
                  const informe = informes.find((i) => i.estudioId === e.id);
                  return (
                    <tr key={e.id}>
                      <td className="td-strong">{formatFecha(e.fechaEstudio)}</td>
                      <td>{tipoEstudioLabel[e.tipoEstudio]}</td>
                      <td className="text-muted">{e.observaciones || "—"}</td>
                      <td>
                        {informe ? (
                          <Badge className="badge-success">Informado</Badge>
                        ) : (
                          <Badge className="badge-warning">Pendiente</Badge>
                        )}
                      </td>
                      <td className="table-actions">
                        <button
                          className="btn-icon"
                          title={e.rutaEstudio ? "Descargar PDF" : "Sin PDF cargado"}
                          disabled={!e.rutaEstudio || descargando === e.id}
                          onClick={() => descargar(e)}
                        >
                          <IconDownload size={18} />
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
