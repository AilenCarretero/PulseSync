import { useMemo, useState, type FormEvent } from "react";
import { ApiError, type Genero } from "@/shared/api";
import {
  ConfirmDialog,
  EmptyState,
  ErrorAlert,
  Field,
  Loading,
  Modal,
  Pagination,
  Select,
  TextInput,
  useToast,
} from "@/shared/ui";
import {
  IconStethoscope,
  IconPlus,
  IconEdit,
  IconTrash,
  IconCalendar,
} from "@/shared/ui/icons";
import {
  useAsync,
  formatHora,
  iniciales,
  generoLabel,
  GENEROS,
} from "@/shared/lib";
import { usuariosApi } from "@/entities/user";
import { medicosApi, type Medico } from "@/entities/doctor";
import {
  disponibilidadesApi,
  DIAS_SEMANA,
  diaSemanaLabel,
  type DiaSemana,
  type Disponibilidad,
} from "@/entities/availability";

/**
 * ABM de médicos para el administrador.
 *
 * Mismo patrón que pacientes pero con una columna adicional para gestionar
 * las disponibilidades horarias del profesional. En el alta, además de
 * crear usuario + médico, carga las franjas iniciales según los días
 * elegidos. Para ediciones posteriores de horarios, el ícono de calendario
 * abre el `DisponibilidadesModal`.
 */
export function AdminMedicosPage() {
  const toast = useToast();
  const medicos = useAsync<Medico[]>(() => medicosApi.listar(), []);
  const [creating, setCreating] = useState(false);
  const [editing, setEditing] = useState<Medico | null>(null);
  const [toDelete, setToDelete] = useState<Medico | null>(null);
  const [delBusy, setDelBusy] = useState(false);
  const [dispOf, setDispOf] = useState<Medico | null>(null);
  const [query, setQuery] = useState("");
  const [page, setPage] = useState(1);

  const filtrados = useMemo(() => {
    const q = query.trim().toLowerCase();
    const list = medicos.data ?? [];
    return q
      ? list.filter((m) => `${m.nombre} ${m.apellido} ${m.matricula} ${m.especializacion}`.toLowerCase().includes(q))
      : list;
  }, [medicos.data, query]);

  const totalPages = Math.max(1, Math.ceil(filtrados.length / 20));
  const pageSafe = Math.min(page, totalPages);
  const visibles = filtrados.slice((pageSafe - 1) * 20, pageSafe * 20);

  const eliminar = async () => {
    if (!toDelete?.id) return;
    setDelBusy(true);
    try {
      await medicosApi.eliminar(toDelete.id);
      toast.success("Médico eliminado", "Se eliminó el médico y su usuario.");
      setToDelete(null);
      medicos.reload();
    } catch (err) {
      toast.error("No se pudo eliminar", err instanceof ApiError ? err.message : undefined);
    } finally {
      setDelBusy(false);
    }
  };

  return (
    <>
      <div className="page-head row-between">
        <div>
          <h2>Médicos</h2>
          <p>Alta, edición y baja de profesionales, sus usuarios y días de atención.</p>
        </div>
        <button className="btn btn-primary" onClick={() => setCreating(true)}>
          <IconPlus size={18} /> Nuevo médico
        </button>
      </div>

      <div className="card card-pad">
        <div className="row mb-4">
          <TextInput
            placeholder="Buscar por nombre, matrícula o especialidad…"
            value={query}
            onChange={(e) => { setQuery(e.target.value); setPage(1); }}
            style={{ maxWidth: 320 }}
          />
          <span className="spacer" />
          <span className="text-sm text-muted">{filtrados.length} médicos</span>
        </div>

        {medicos.loading ? (
          <Loading />
        ) : filtrados.length === 0 ? (
          <EmptyState icon={<IconStethoscope size={42} />} title="No hay médicos" hint="Cargá el primero con 'Nuevo médico'." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr><th>Profesional</th><th>Matrícula</th><th>Especialidad</th><th>DNI</th><th></th></tr>
              </thead>
              <tbody>
                {visibles.map((m) => (
                  <tr key={m.id}>
                    <td>
                      <div className="row !gap-2.5">
                        <span className="avatar h-[34px] w-[34px] text-xs">{iniciales(m.nombre, m.apellido)}</span>
                        <span className="td-strong">Dr/a. {m.nombre} {m.apellido}</span>
                      </div>
                    </td>
                    <td className="mono">{m.matricula}</td>
                    <td>{m.especializacion}</td>
                    <td className="mono">{m.dni}</td>
                    <td className="table-actions">
                      <button className="btn-icon" title="Días y horarios" onClick={() => setDispOf(m)}><IconCalendar size={17} /></button>
                      <button className="btn-icon" title="Editar" onClick={() => setEditing(m)}><IconEdit size={17} /></button>
                      <button className="btn-icon text-danger" title="Eliminar" onClick={() => setToDelete(m)}><IconTrash size={17} /></button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <Pagination page={pageSafe} totalPages={totalPages} onChange={setPage} />
      </div>

      {(creating || editing) && (
        <MedicoFormModal
          medico={editing}
          onClose={() => { setCreating(false); setEditing(null); }}
          onSaved={() => {
            setCreating(false);
            setEditing(null);
            medicos.reload();
            toast.success(editing ? "Médico actualizado" : "Médico creado");
          }}
        />
      )}

      {toDelete && (
        <ConfirmDialog
          title="Eliminar médico"
          message={`¿Eliminar a Dr/a. ${toDelete.nombre} ${toDelete.apellido}? Se borrará también su usuario de acceso.`}
          confirmLabel="Eliminar"
          danger
          busy={delBusy}
          onConfirm={eliminar}
          onCancel={() => setToDelete(null)}
        />
      )}

      {dispOf && (
        <DisponibilidadesModal medico={dispOf} onClose={() => setDispOf(null)} />
      )}
    </>
  );
}

/**
 * Modal reutilizable de alta/edición de médicos.
 * En el alta carga las disponibilidades iniciales según los días elegidos;
 * la duración del turno es fija (40 minutos, regla de negocio).
 */
function MedicoFormModal({
  medico,
  onClose,
  onSaved,
}: {
  medico: Medico | null;
  onClose: () => void;
  onSaved: () => void;
}) {
  const isEdit = !!medico;
  const [form, setForm] = useState<Medico>(
    medico ?? {
      nombre: "", apellido: "", dni: "", genero: "FEMENINO",
      fechaNacimiento: "", telefono: "", matricula: "", especializacion: "",
    },
  );
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  // Días de atención (solo en el alta).
  const [dias, setDias] = useState<DiaSemana[]>(["LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES"]);
  const [horaInicio, setHoraInicio] = useState("08:00");
  const [horaFin, setHoraFin] = useState("14:00");
  // Duración fija de 40 minutos por turno: regla de negocio de la clínica.
  // No se expone en el formulario porque no puede modificarse desde el cliente.
  const DURACION_TURNO_MIN = 40;
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const set = <K extends keyof Medico>(k: K, v: Medico[K]) => setForm((f) => ({ ...f, [k]: v }));
  const toggleDia = (d: DiaSemana) =>
    setDias((prev) => (prev.includes(d) ? prev.filter((x) => x !== d) : [...prev, d]));

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setBusy(true);

    if (isEdit && medico?.id) {
      try {
        await medicosApi.actualizar(medico.id, form);
        onSaved();
      } catch (err) {
        setError(err instanceof ApiError ? err.message : "No se pudo guardar.");
      } finally {
        setBusy(false);
      }
      return;
    }

    // Alta: usuario -> medico -> disponibilidades (con limpieza si falla).
    let usuarioId: number | undefined;
    try {
      const usuario = await usuariosApi.crear({ email: email.trim(), password, rol: "MEDICO" });
      usuarioId = usuario.id;
      const creado = await medicosApi.crear({ ...form, usuarioId });
      if (creado.id) {
        for (const d of dias) {
          await disponibilidadesApi
            .crearParaMedico(creado.id, { diaSemana: d, horaInicio, horaFin, duracionTurno: DURACION_TURNO_MIN, activo: true })
            .catch(() => undefined);
        }
      }
      onSaved();
    } catch (err) {
      if (usuarioId) await usuariosApi.eliminar(usuarioId).catch(() => undefined);
      setError(err instanceof ApiError ? err.message : "No se pudo crear el médico.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal
      title={isEdit ? "Editar médico" : "Nuevo médico"}
      size="lg"
      onClose={onClose}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>Cancelar</button>
          <button className="btn btn-primary" form="medico-form" type="submit" disabled={busy}>
            {busy ? "Guardando..." : isEdit ? "Guardar cambios" : "Crear médico"}
          </button>
        </>
      }
    >
      <form id="medico-form" onSubmit={submit}>
        {error && <ErrorAlert message={error} />}

        {!isEdit && (
          <>
            <h4 className="mb-2.5 text-primary-dark">Usuario de acceso</h4>
            <div className="form-grid">
              <Field label="Email" required>
                <TextInput type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
              </Field>
              <Field label="Contraseña" required>
                <TextInput type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
              </Field>
            </div>
            <hr className="divider" />
          </>
        )}

        <h4 className="mb-2.5 text-primary-dark">Datos del profesional</h4>
        <div className="form-grid">
          <Field label="Nombre" required>
            <TextInput value={form.nombre} onChange={(e) => set("nombre", e.target.value)} required />
          </Field>
          <Field label="Apellido" required>
            <TextInput value={form.apellido} onChange={(e) => set("apellido", e.target.value)} required />
          </Field>
          <Field label="DNI" required>
            <TextInput value={form.dni} onChange={(e) => set("dni", e.target.value)} required />
          </Field>
          <Field label="Género" required>
            <Select value={form.genero} onChange={(e) => set("genero", e.target.value as Genero)}>
              {GENEROS.map((g) => (<option key={g} value={g}>{generoLabel[g]}</option>))}
            </Select>
          </Field>
          <Field label="Matrícula" required>
            <TextInput value={form.matricula} onChange={(e) => set("matricula", e.target.value)} required />
          </Field>
          <Field label="Especialización" required>
            <TextInput value={form.especializacion} onChange={(e) => set("especializacion", e.target.value)} required />
          </Field>
          <Field label="Fecha de nacimiento">
            <TextInput type="date" value={form.fechaNacimiento ?? ""} onChange={(e) => set("fechaNacimiento", e.target.value || null)} />
          </Field>
          <Field label="Teléfono">
            <TextInput value={form.telefono ?? ""} onChange={(e) => set("telefono", e.target.value)} />
          </Field>
        </div>

        {!isEdit && (
          <>
            <hr className="divider" />
            <h4 className="mb-2.5 text-primary-dark">Días y horario de atención</h4>
            <div className="tag-list mb-3.5">
              {DIAS_SEMANA.map((d) => (
                <button
                  type="button"
                  key={d}
                  className={`tag cursor-pointer border-none ${dias.includes(d) ? "blue" : ""}`}
                  onClick={() => toggleDia(d)}
                >
                  {diaSemanaLabel[d]}
                </button>
              ))}
            </div>
            <div className="form-grid">
              <Field label="Hora inicio">
                <TextInput type="time" value={horaInicio} onChange={(e) => setHoraInicio(e.target.value)} />
              </Field>
              <Field label="Hora fin">
                <TextInput type="time" value={horaFin} onChange={(e) => setHoraFin(e.target.value)} />
              </Field>
            </div>
          </>
        )}
      </form>
    </Modal>
  );
}

// =====================================================================
//  Modal de gestión de disponibilidades (días y horarios) post-alta.
//  Lista las disponibilidades del médico y permite agregar / eliminar.
// =====================================================================
function DisponibilidadesModal({
  medico,
  onClose,
}: {
  medico: Medico;
  onClose: () => void;
}) {
  const toast = useToast();
  const list = useAsync<Disponibilidad[]>(
    () => (medico.id ? disponibilidadesApi.porMedico(medico.id) : Promise.resolve([])),
    [medico.id],
  );

  const [dia, setDia] = useState<DiaSemana>("LUNES");
  const [horaInicio, setHoraInicio] = useState("08:00");
  const [horaFin, setHoraFin] = useState("12:00");
  // Duración fija de 40 min (regla de negocio): no se muestra ni se modifica.
  const DURACION_TURNO_MIN = 40;
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const agregar = async (e: FormEvent) => {
    e.preventDefault();
    if (!medico.id) return;
    setError(null);
    setBusy(true);
    try {
      await disponibilidadesApi.crearParaMedico(medico.id, {
        diaSemana: dia,
        horaInicio,
        horaFin,
        duracionTurno: DURACION_TURNO_MIN,
        activo: true,
      });
      toast.success("Disponibilidad agregada");
      list.reload();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "No se pudo agregar.");
    } finally {
      setBusy(false);
    }
  };

  const eliminar = async (d: Disponibilidad) => {
    if (!d.id) return;
    try {
      await disponibilidadesApi.eliminar(d.id);
      toast.success("Disponibilidad eliminada");
      list.reload();
    } catch (err) {
      toast.error("No se pudo eliminar", err instanceof ApiError ? err.message : undefined);
    }
  };

  return (
    <Modal
      title={`Disponibilidades · Dr/a. ${medico.nombre} ${medico.apellido}`}
      size="lg"
      onClose={onClose}
      footer={
        <button className="btn btn-ghost" onClick={onClose}>Cerrar</button>
      }
    >
      {list.loading ? (
        <Loading />
      ) : (list.data ?? []).length === 0 ? (
        <EmptyState icon={<IconCalendar size={36} />} title="Sin disponibilidades cargadas" />
      ) : (
        <div className="table-wrap mb-4">
          <table className="table">
            <thead>
              <tr><th>Día</th><th>Desde</th><th>Hasta</th><th>Duración</th><th></th></tr>
            </thead>
            <tbody>
              {list.data?.map((d) => (
                <tr key={d.id}>
                  <td className="td-strong">{diaSemanaLabel[d.diaSemana]}</td>
                  <td className="mono">{formatHora(d.horaInicio)}</td>
                  <td className="mono">{formatHora(d.horaFin)}</td>
                  <td>{d.duracionTurno} min</td>
                  <td className="table-actions">
                    <button className="btn-icon text-danger" title="Eliminar" onClick={() => eliminar(d)}>
                      <IconTrash size={17} />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <h4 className="mb-2.5 text-primary-dark">Agregar nueva disponibilidad</h4>
      {error && <ErrorAlert message={error} />}
      <form onSubmit={agregar}>
        <div className="form-grid">
          <Field label="Día" required>
            <Select value={dia} onChange={(e) => setDia(e.target.value as DiaSemana)}>
              {DIAS_SEMANA.map((d) => (<option key={d} value={d}>{diaSemanaLabel[d]}</option>))}
            </Select>
          </Field>
          <Field label="Hora inicio" required>
            <TextInput type="time" value={horaInicio} onChange={(e) => setHoraInicio(e.target.value)} />
          </Field>
          <Field label="Hora fin" required>
            <TextInput type="time" value={horaFin} onChange={(e) => setHoraFin(e.target.value)} />
          </Field>
        </div>
        <div className="row justify-end">
          <button type="submit" className="btn btn-primary" disabled={busy}>
            {busy ? "Agregando..." : "Agregar"}
          </button>
        </div>
      </form>
    </Modal>
  );
}
