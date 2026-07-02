import { useMemo, useState, type FormEvent } from "react";
import { ApiError } from "@/shared/api";
import {
  Badge,
  ConfirmDialog,
  EmptyState,
  ErrorAlert,
  Field,
  Loading,
  Modal,
  Pagination,
  Select,
  TextArea,
  TextInput,
  useToast,
} from "@/shared/ui";
import { IconCalendar, IconPlus, IconEdit, IconTrash, IconCheck, IconFile } from "@/shared/ui/icons";
import {
  useAsync,
  formatFecha,
  formatHora,
  hoyISO,
} from "@/shared/lib";
import { pacientesApi, type Paciente } from "@/entities/patient";
import { medicosApi, type Medico } from "@/entities/doctor";
import { centrosApi, type CentroMedico } from "@/entities/medical-center";
import {
  turnosApi,
  ESTADOS_TURNO,
  TIPOS_TURNO,
  estadoTurnoBadge,
  estadoTurnoLabel,
  tipoTurnoLabel,
  type EstadoTurno,
  type TipoTurno,
  type Turno,
} from "@/entities/appointment";
import { pagosApi, type Pago } from "@/entities/payment";
import { useTurnosRealtime } from "@/shared/realtime/useTurnosRealtime";

/**
 * ABM de turnos para el administrador.
 *
 * Tabla maestra de todos los turnos con filtros (estado + búsqueda libre
 * del topbar), creación y edición en un modal compartido (`TurnoFormModal`)
 * y eliminación con `ConfirmDialog`. Combina varias entidades (turnos,
 * pacientes, médicos, centros) y las carga en paralelo para resolver los
 * nombres en cada fila.
 */
export function AdminTurnosPage() {
  const toast = useToast();
  const turnos = useAsync<Turno[]>(() => turnosApi.listar(), []);
  const pacientes = useAsync<Paciente[]>(() => pacientesApi.listar(), []);
  const medicos = useAsync<Medico[]>(() => medicosApi.listar(), []);
  const centros = useAsync<CentroMedico[]>(() => centrosApi.listar().catch(() => []), []);
  const pagos = useAsync<Pago[]>(() => pagosApi.listar(), []);

  // Tiempo real: cuando el backend avisa que los turnos cambiaron, recargamos.
  useTurnosRealtime(() => {
    turnos.reload();
    pagos.reload();
  });

  const [editing, setEditing] = useState<Turno | null>(null);
  const [creating, setCreating] = useState(false);
  const [toDelete, setToDelete] = useState<Turno | null>(null);
  const [delBusy, setDelBusy] = useState(false);
  const [confirmingId, setConfirmingId] = useState<number | null>(null);
  const [aprobandoPagoId, setAprobandoPagoId] = useState<number | null>(null);
  const [query, setQuery] = useState<string>("");
  const [estadoFilter, setEstadoFilter] = useState<string>("");
  const [page, setPage] = useState(1);

  const nombrePaciente = (id?: number | null) => {
    const p = pacientes.data?.find((x) => x.id === id);
    return p ? `${p.nombre} ${p.apellido}` : "—";
  };
  const nombreMedico = (id?: number | null) => {
    const m = medicos.data?.find((x) => x.id === id);
    return m ? `Dr/a. ${m.nombre} ${m.apellido}` : "—";
  };

  const filtrados = useMemo(() => {
    const q = query.trim().toLowerCase();
    const hoy = hoyISO();
    return (turnos.data ?? [])
      .filter((t) => (estadoFilter ? t.estadoTurno === estadoFilter : true))
      .filter((t) =>
        q
          ? `${nombrePaciente(t.pacienteId)} ${nombreMedico(t.medicoId)} ${t.descripcion ?? ""}`
              .toLowerCase()
              .includes(q)
          : true,
      )
      .sort((a, b) => {
        const aKey = a.fecha + a.hora;
        const bKey = b.fecha + b.hora;
        const aPasado = a.fecha < hoy;
        const bPasado = b.fecha < hoy;
        // Próximos (hoy/futuro) primero; dentro de cada grupo, por fecha ascendente.
        if (aPasado !== bPasado) return aPasado ? 1 : -1;
        return aKey.localeCompare(bKey);
      });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [turnos.data, pacientes.data, medicos.data, query, estadoFilter]);

  const totalPages = Math.max(1, Math.ceil(filtrados.length / 20));
  const pageSafe = Math.min(page, totalPages);
  const visibles = filtrados.slice((pageSafe - 1) * 20, pageSafe * 20);

  const eliminar = async () => {
    if (!toDelete?.id) return;
    setDelBusy(true);
    try {
      await turnosApi.eliminar(toDelete.id);
      toast.success("Turno eliminado");
      setToDelete(null);
      turnos.reload();
    } catch (err) {
      toast.error("No se pudo eliminar", err instanceof ApiError ? err.message : undefined);
    } finally {
      setDelBusy(false);
    }
  };

  // Confirma el turno (p. ej. al recibir el pago). Dispara la notificación al paciente.
  const confirmar = async (t: Turno) => {
    if (!t.id) return;
    setConfirmingId(t.id);
    try {
      await turnosApi.confirmar(t.id);
      toast.success("Turno confirmado");
      turnos.reload();
    } catch (err) {
      toast.error("No se pudo confirmar", err instanceof ApiError ? err.message : undefined);
    } finally {
      setConfirmingId(null);
    }
  };

  // Pago vinculado a un turno (si lo tiene), para mostrar el estado y el botón de aprobar.
  const pagoDeTurno = (t: Turno): Pago | null =>
    t.pagoId != null ? pagos.data?.find((p) => p.id === t.pagoId) ?? null : null;

  // Acredita el pago de un turno: dispara el comprobante hacia el paciente.
  const aprobarPago = async (pago: Pago) => {
    if (!pago.id) return;
    setAprobandoPagoId(pago.id);
    try {
      await pagosApi.aprobar(pago.id);
      toast.success("Pago aprobado y turno confirmado");
      // Aprobar el pago también confirma el turno: recargamos ambos.
      pagos.reload();
      turnos.reload();
    } catch (err) {
      toast.error("No se pudo aprobar el pago", err instanceof ApiError ? err.message : undefined);
    } finally {
      setAprobandoPagoId(null);
    }
  };

  const loading = turnos.loading || pacientes.loading || medicos.loading;

  return (
    <>
      <div className="page-head row-between">
        <div>
          <h2>Gestión de Turnos</h2>
          <p>Creá, editá o cancelá turnos del centro.</p>
        </div>
        <button className="btn btn-primary" onClick={() => setCreating(true)}>
          <IconPlus size={18} /> Nuevo turno
        </button>
      </div>

      <div className="card card-pad">
        <div className="row mb-4">
          <Select value={estadoFilter} onChange={(e) => { setEstadoFilter(e.target.value); setPage(1); }} style={{ maxWidth: 220 }}>
            <option value="">Todos los estados</option>
            {ESTADOS_TURNO.map((s) => (
              <option key={s} value={s}>{estadoTurnoLabel[s]}</option>
            ))}
          </Select>
          <TextInput
            placeholder="Buscar por paciente o médico…"
            value={query}
            onChange={(e) => { setQuery(e.target.value); setPage(1); }}
            style={{ maxWidth: 280 }}
          />
          <span className="spacer" />
          <span className="text-sm text-muted">{filtrados.length} turnos</span>
        </div>

        {loading ? (
          <Loading />
        ) : filtrados.length === 0 ? (
          <EmptyState icon={<IconCalendar size={42} />} title="No hay turnos que coincidan" />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Fecha</th>
                  <th>Hora</th>
                  <th>Paciente</th>
                  <th>Médico</th>
                  <th>Tipo</th>
                  <th>Estado</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {visibles.map((t) => {
                  const pago = pagoDeTurno(t);
                  return (
                    <tr key={t.id}>
                      <td className="td-strong">{formatFecha(t.fecha)}</td>
                      <td className="mono">{formatHora(t.hora)}</td>
                      <td>{nombrePaciente(t.pacienteId)}</td>
                      <td>{nombreMedico(t.medicoId)}</td>
                      <td>{tipoTurnoLabel[t.tipoTurno]}</td>
                      <td>
                        <Badge className={estadoTurnoBadge[t.estadoTurno ?? "PENDIENTE"]}>
                          {estadoTurnoLabel[t.estadoTurno ?? "PENDIENTE"]}
                        </Badge>
                      </td>
                      <td className="table-actions">
                        {pago?.estadoPago === "PENDIENTE" && (
                          <button
                            className="btn-icon text-success"
                            title="Aprobar pago (genera comprobante)"
                            disabled={aprobandoPagoId === pago.id}
                            onClick={() => aprobarPago(pago)}
                          >
                            <IconFile size={17} />
                          </button>
                        )}
                        {t.estadoTurno === "PENDIENTE" && (
                          <button
                            className="btn-icon text-success"
                            title="Confirmar turno"
                            disabled={confirmingId === t.id}
                            onClick={() => confirmar(t)}
                          >
                            <IconCheck size={17} />
                          </button>
                        )}
                        <button className="btn-icon" title="Editar" onClick={() => setEditing(t)}><IconEdit size={17} /></button>
                        <button className="btn-icon text-danger" title="Eliminar" onClick={() => setToDelete(t)}><IconTrash size={17} /></button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
        <Pagination page={pageSafe} totalPages={totalPages} onChange={setPage} />
      </div>

      {(creating || editing) && (
        <TurnoFormModal
          turno={editing}
          pacientes={pacientes.data ?? []}
          medicos={medicos.data ?? []}
          centroId={centros.data?.[0]?.id ?? null}
          onClose={() => {
            setCreating(false);
            setEditing(null);
          }}
          onSaved={() => {
            setCreating(false);
            setEditing(null);
            turnos.reload();
            toast.success(editing ? "Turno actualizado" : "Turno creado");
          }}
        />
      )}

      {toDelete && (
        <ConfirmDialog
          title="Eliminar turno"
          message={`¿Eliminar el turno del ${formatFecha(toDelete.fecha)} a las ${formatHora(toDelete.hora)}? Esta acción no se puede deshacer.`}
          confirmLabel="Eliminar"
          danger
          busy={delBusy}
          onConfirm={eliminar}
          onCancel={() => setToDelete(null)}
        />
      )}
    </>
  );
}

/**
 * Modal reutilizable de alta/edición de turnos.
 * Se monta tanto al crear como al editar; el modo se infiere de si recibe
 * `turno` por props (edición) o no (alta).
 */
function TurnoFormModal({
  turno,
  pacientes,
  medicos,
  centroId,
  onClose,
  onSaved,
}: {
  turno: Turno | null;
  pacientes: Paciente[];
  medicos: Medico[];
  centroId: number | null;
  onClose: () => void;
  onSaved: () => void;
}) {
  const isEdit = !!turno;
  const [form, setForm] = useState<Turno>(
    turno ?? {
      fecha: hoyISO(),
      hora: "09:00",
      tipoTurno: "CONSULTA",
      estadoTurno: "PENDIENTE",
      duracionTurno: 30,
      descripcion: "",
      pacienteId: null,
      medicoId: null,
      centroMedicoId: centroId,
    },
  );
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const set = <K extends keyof Turno>(k: K, v: Turno[K]) => setForm((f) => ({ ...f, [k]: v }));

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    if (!form.pacienteId) return setError("Seleccioná un paciente.");
    if (!form.medicoId) return setError("Seleccioná un médico.");
    setBusy(true);
    try {
      const payload: Turno = { ...form, centroMedicoId: form.centroMedicoId ?? centroId };
      if (isEdit && turno?.id) {
        await turnosApi.actualizar(turno.id, payload);
      } else {
        await turnosApi.crear(payload);
      }
      onSaved();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "No se pudo guardar el turno.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal
      title={isEdit ? "Editar turno" : "Nuevo turno"}
      onClose={onClose}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>Cancelar</button>
          <button className="btn btn-primary" form="turno-form" type="submit" disabled={busy}>
            {busy ? "Guardando..." : isEdit ? "Guardar cambios" : "Crear turno"}
          </button>
        </>
      }
    >
      <form id="turno-form" onSubmit={submit}>
        {error && <ErrorAlert message={error} />}
        <Field label="Paciente" required>
          <Select value={form.pacienteId ?? ""} onChange={(e) => set("pacienteId", e.target.value ? Number(e.target.value) : null)} required>
            <option value="">Seleccioná...</option>
            {pacientes.map((p) => (
              <option key={p.id} value={p.id}>{p.nombre} {p.apellido} · DNI {p.dni}</option>
            ))}
          </Select>
        </Field>
        <Field label="Médico" required>
          <Select value={form.medicoId ?? ""} onChange={(e) => set("medicoId", e.target.value ? Number(e.target.value) : null)} required>
            <option value="">Seleccioná...</option>
            {medicos.map((m) => (
              <option key={m.id} value={m.id}>Dr/a. {m.nombre} {m.apellido} · {m.especializacion}</option>
            ))}
          </Select>
        </Field>
        <div className="form-grid">
          <Field label="Fecha" required>
            <TextInput type="date" value={form.fecha} onChange={(e) => set("fecha", e.target.value)} required />
          </Field>
          <Field label="Hora" required>
            <TextInput type="time" value={formatHora(form.hora)} onChange={(e) => set("hora", e.target.value)} required />
          </Field>
          <Field label="Tipo">
            <Select value={form.tipoTurno} onChange={(e) => set("tipoTurno", e.target.value as TipoTurno)}>
              {TIPOS_TURNO.map((t) => (<option key={t} value={t}>{tipoTurnoLabel[t]}</option>))}
            </Select>
          </Field>
          <Field label="Estado">
            <Select value={form.estadoTurno ?? "PENDIENTE"} onChange={(e) => set("estadoTurno", e.target.value as EstadoTurno)}>
              {ESTADOS_TURNO.map((s) => (<option key={s} value={s}>{estadoTurnoLabel[s]}</option>))}
            </Select>
          </Field>
          <Field label="Duración (min)">
            <TextInput type="number" min={5} value={form.duracionTurno ?? 30} onChange={(e) => set("duracionTurno", Number(e.target.value))} />
          </Field>
        </div>
        <Field label="Motivo / descripción">
          <TextArea value={form.descripcion ?? ""} onChange={(e) => set("descripcion", e.target.value)} />
        </Field>
      </form>
    </Modal>
  );
}
