import { useState, type FormEvent } from "react";
import { ApiError } from "@/shared/api";
import {
  Badge,
  EmptyState,
  ErrorAlert,
  Field,
  Loading,
  Modal,
  TextArea,
  useToast,
} from "@/shared/ui";
import { IconFile, IconPlus } from "@/shared/ui/icons";
import { useAsync, formatFecha, iniciales } from "@/shared/lib";
import { pacientesApi, type Paciente } from "@/entities/patient";
import { historiasApi } from "@/entities/clinical-history";
import { tipoEstudioLabel, type Estudio } from "@/entities/study";
import { informesApi } from "@/entities/report";

/**
 * Pantalla "Estudios pendientes de informe" del médico.
 *
 * Lista todos los estudios cargados que aún no tienen un informe médico
 * asociado, agrupados por paciente y ordenados por fecha (más recientes
 * primero). Cada fila tiene un botón "Informar" que abre un modal con un
 * formulario corto para emitir el informe asociado a ese estudio puntual.
 *
 * Implementación: como el DTO de estudio no trae el paciente, se hace un
 * cruce N+1 controlado (listar pacientes → para cada uno listar sus
 * estudios sin informe). Es aceptable dado el volumen del MVP.
 */
// Estudio enriquecido con paciente + historiaClinicaId (lookup local porque el
// DTO del backend no incluye el paciente como referencia).
interface EstudioPendiente {
  estudio: Estudio;
  paciente: Paciente;
  historiaClinicaId: number;
}

export function DoctorPendingPage() {
  const data = useAsync<EstudioPendiente[]>(async () => {
    const pacientes = await pacientesApi.listar();
    const pendientes: EstudioPendiente[] = [];
    // N+1 controlado: con el volumen del MVP (~5 pacientes) es aceptable y evita
    // tocar el backend para exponer un endpoint específico.
    for (const p of pacientes) {
      if (!p.historiaClinicaId) continue;
      const estudios = await historiasApi.estudios(p.historiaClinicaId).catch(() => []);
      for (const e of estudios) {
        if (!e.informeId) {
          pendientes.push({ estudio: e, paciente: p, historiaClinicaId: p.historiaClinicaId });
        }
      }
    }
    // Más recientes primero.
    pendientes.sort((a, b) => b.estudio.fechaEstudio.localeCompare(a.estudio.fechaEstudio));
    return pendientes;
  }, []);

  const [emitting, setEmitting] = useState<EstudioPendiente | null>(null);

  return (
    <>
      <div className="page-head">
        <h2>Estudios pendientes de informar</h2>
        <p>Estudios cargados sin informe médico asociado.</p>
      </div>

      <div className="card card-pad">
        {data.loading ? (
          <Loading />
        ) : (data.data ?? []).length === 0 ? (
          <EmptyState icon={<IconFile size={42} />} title="No hay estudios pendientes" hint="Todos los estudios están informados." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Paciente</th>
                  <th>Estudio</th>
                  <th>Fecha</th>
                  <th>Observaciones</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {data.data?.map(({ estudio, paciente, historiaClinicaId }) => (
                  <tr key={estudio.id}>
                    <td>
                      <div className="row !gap-2.5">
                        <span className="avatar h-[34px] w-[34px] text-xs">{iniciales(paciente.nombre, paciente.apellido)}</span>
                        <span className="td-strong">{paciente.nombre} {paciente.apellido}</span>
                      </div>
                    </td>
                    <td>{tipoEstudioLabel[estudio.tipoEstudio]}</td>
                    <td className="td-strong">{formatFecha(estudio.fechaEstudio)}</td>
                    <td className="text-muted">{estudio.observaciones || "—"}</td>
                    <td className="table-actions">
                      <Badge className="badge-warning">Pendiente</Badge>
                      <button
                        className="btn btn-primary btn-sm"
                        onClick={() => setEmitting({ estudio, paciente, historiaClinicaId })}
                      >
                        <IconPlus size={15} /> Informar
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {emitting && (
        <EmitirInformeModal
          item={emitting}
          onClose={() => setEmitting(null)}
          onDone={() => {
            setEmitting(null);
            data.reload();
          }}
        />
      )}
    </>
  );
}

function EmitirInformeModal({
  item,
  onClose,
  onDone,
}: {
  item: EstudioPendiente;
  onClose: () => void;
  onDone: () => void;
}) {
  const toast = useToast();
  const [anotaciones, setAnotaciones] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setBusy(true);
    try {
      await informesApi.crearParaHistoria(item.historiaClinicaId, {
        anotaciones: anotaciones || undefined,
        fechaEmision: ahoraISO(),
        estudioId: item.estudio.id,
      });
      toast.success("Informe emitido", `Asociado al ${tipoEstudioLabel[item.estudio.tipoEstudio]} del ${formatFecha(item.estudio.fechaEstudio)}.`);
      onDone();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "No se pudo emitir el informe.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal
      title="Emitir informe"
      onClose={onClose}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>Cancelar</button>
          <button className="btn btn-primary" form="emitir-form" type="submit" disabled={busy}>
            {busy ? "Emitiendo..." : "Emitir informe"}
          </button>
        </>
      }
    >
      <form id="emitir-form" onSubmit={submit}>
        {error && <ErrorAlert message={error} />}
        <p className="mb-3.5 text-sm text-muted">
          Paciente: <strong className="text-text">{item.paciente.nombre} {item.paciente.apellido}</strong> ·{" "}
          {tipoEstudioLabel[item.estudio.tipoEstudio]} del {formatFecha(item.estudio.fechaEstudio)}
        </p>
        <Field label="Anotaciones del informe" required>
          <TextArea
            placeholder="Conclusiones del estudio..."
            value={anotaciones}
            onChange={(e) => setAnotaciones(e.target.value)}
            required
            style={{ minHeight: 140 }}
          />
        </Field>
      </form>
    </Modal>
  );
}

function ahoraISO(): string {
  const d = new Date();
  const p = (n: number) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`;
}
