import { useState } from "react";
import { useAuth } from "@/features/auth/session";
import { ApiError } from "@/shared/api";
import { Badge, EmptyState, Loading, useToast } from "@/shared/ui";
import { IconFile, IconRecords, IconDownload } from "@/shared/ui/icons";
import {
  useAsync,
  descargarBlob,
  formatFecha,
  formatFechaHora,
} from "@/shared/lib";
import { historiasApi, type HistoriaClinica } from "@/entities/clinical-history";
import { estudiosApi, tipoEstudioLabel, type Estudio } from "@/entities/study";
import type { Informe } from "@/entities/report";

/**
 * Vista de la historia clínica del paciente.
 *
 * Muestra el resumen clínico, listado de estudios e informes asociados
 * y permite descargar los PDFs cargados por el equipo médico.
 *
 * Regla de negocio: el paciente SÓLO consulta y descarga; nunca puede
 * subir estudios él mismo (un electrocardiograma, por ejemplo, lo carga
 * el técnico/médico que lo realiza). Por eso esta pantalla no expone
 * ningún input de tipo "file".
 */
export function PatientHistoryPage() {
  const { user } = useAuth();
  const pacienteId = user?.pacienteId ?? 0;
  const toast = useToast();
  const [descargando, setDescargando] = useState<number | null>(null);

  const data = useAsync(async () => {
    const historia = await historiasApi.porPaciente(pacienteId).catch(() => null);
    if (!historia?.id) return { historia: null, estudios: [] as Estudio[], informes: [] as Informe[] };
    const [estudios, informes] = await Promise.all([
      historiasApi.estudios(historia.id),
      historiasApi.informes(historia.id),
    ]);
    return { historia, estudios, informes };
  }, [pacienteId]);

  const informePorEstudio = (estudioId?: number) => {
    if (!estudioId) return undefined;
    return data.data?.informes.find((i) => i.estudioId === estudioId);
  };

  const descargar = async (e: Estudio) => {
    if (!e.id) return;
    setDescargando(e.id);
    try {
      const blob = await estudiosApi.descargarArchivo(e.id);
      const nombre = `estudio-${e.id}-${e.tipoEstudio.toLowerCase()}.pdf`;
      descargarBlob(blob, nombre);
    } catch (err) {
      toast.error("No se pudo descargar", err instanceof ApiError ? err.message : undefined);
    } finally {
      setDescargando(null);
    }
  };

  const historia: HistoriaClinica | null = data.data?.historia ?? null;

  return (
    <>
      <div className="page-head">
        <h2>Historia Clínica</h2>
        <p>Tus estudios, informes y observaciones médicas.</p>
      </div>

      {data.loading ? (
        <Loading />
      ) : !historia ? (
        <div className="card card-pad">
          <EmptyState
            icon={<IconRecords size={42} />}
            title="Todavía no tenés una historia clínica abierta"
            hint="Se creará automáticamente con tu primera consulta."
          />
        </div>
      ) : (
        <div className="stack">
          <div className="card card-pad">
            <h3 className="card-title mb-3.5"><IconRecords size={20} /> Resumen clínico</h3>
            <div className="info-row">
              <span className="k">Historia abierta el</span>
              <span className="v">{formatFecha(historia.fechaCreacion)}</span>
            </div>
            <div className="info-row">
              <span className="k">Observación general</span>
              <span className="v max-w-[460px]">{historia.observacionGeneral || "—"}</span>
            </div>
          </div>

          <div className="card card-pad">
            <div className="card-header">
              <h3 className="card-title"><IconFile size={20} /> Estudios e informes</h3>
              <Badge className="badge-info">{data.data?.estudios.length ?? 0} estudios</Badge>
            </div>

            {(data.data?.estudios ?? []).length === 0 ? (
              <EmptyState icon={<IconFile size={40} />} title="Aún no hay estudios cargados" />
            ) : (
              <div className="table-wrap">
                <table className="table">
                  <thead>
                    <tr>
                      <th>Fecha</th>
                      <th>Estudio</th>
                      <th>Observaciones</th>
                      <th>Informe médico</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.data?.estudios.map((e) => {
                      const informe = informePorEstudio(e.id);
                      return (
                        <tr key={e.id}>
                          <td className="td-strong">{formatFecha(e.fechaEstudio)}</td>
                          <td>{tipoEstudioLabel[e.tipoEstudio]}</td>
                          <td className="text-muted">{e.observaciones || "—"}</td>
                          <td>
                            {informe ? (
                              <span title={`Emitido ${formatFechaHora(informe.fechaEmision)}`}>
                                {informe.anotaciones || "Informe disponible"}
                              </span>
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
      )}
    </>
  );
}
