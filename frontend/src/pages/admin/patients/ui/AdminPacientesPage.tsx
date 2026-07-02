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
import { IconUsers, IconPlus, IconEdit, IconTrash } from "@/shared/ui/icons";
import {
  useAsync,
  calcularEdad,
  hoyISO,
  iniciales,
  generoLabel,
  GENEROS,
} from "@/shared/lib";
import { usuariosApi } from "@/entities/user";
import { pacientesApi, type Paciente } from "@/entities/patient";
import { historiasApi } from "@/entities/clinical-history";

/**
 * ABM de pacientes para el administrador.
 *
 * Lista filtrable de pacientes (usa la búsqueda global del topbar) con
 * alta, edición y baja. En el alta, el flujo crea de forma encadenada
 * el usuario de acceso, el paciente y su historia clínica abierta; si
 * la creación del paciente falla, se hace rollback del usuario para no
 * dejar registros huérfanos.
 */
export function AdminPacientesPage() {
  const toast = useToast();
  const pacientes = useAsync<Paciente[]>(() => pacientesApi.listar(), []);
  const [creating, setCreating] = useState(false);
  const [editing, setEditing] = useState<Paciente | null>(null);
  const [toDelete, setToDelete] = useState<Paciente | null>(null);
  const [delBusy, setDelBusy] = useState(false);
  const [query, setQuery] = useState("");
  const [page, setPage] = useState(1);

  const filtrados = useMemo(() => {
    const q = query.trim().toLowerCase();
    const list = pacientes.data ?? [];
    return q
      ? list.filter((p) => `${p.nombre} ${p.apellido} ${p.dni}`.toLowerCase().includes(q))
      : list;
  }, [pacientes.data, query]);

  const totalPages = Math.max(1, Math.ceil(filtrados.length / 20));
  const pageSafe = Math.min(page, totalPages);
  const visibles = filtrados.slice((pageSafe - 1) * 20, pageSafe * 20);

  const eliminar = async () => {
    if (!toDelete?.id) return;
    setDelBusy(true);
    try {
      await pacientesApi.eliminar(toDelete.id);
      toast.success("Paciente eliminado", "Se eliminó el paciente y su usuario.");
      setToDelete(null);
      pacientes.reload();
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
          <h2>Pacientes</h2>
          <p>Alta, edición y baja de pacientes y sus usuarios de acceso.</p>
        </div>
        <button className="btn btn-primary" onClick={() => setCreating(true)}>
          <IconPlus size={18} /> Nuevo paciente
        </button>
      </div>

      <div className="card card-pad">
        <div className="row mb-4">
          <TextInput
            placeholder="Buscar por nombre o DNI…"
            value={query}
            onChange={(e) => { setQuery(e.target.value); setPage(1); }}
            style={{ maxWidth: 280 }}
          />
          <span className="spacer" />
          <span className="text-sm text-muted">{filtrados.length} pacientes</span>
        </div>

        {pacientes.loading ? (
          <Loading />
        ) : filtrados.length === 0 ? (
          <EmptyState icon={<IconUsers size={42} />} title="No hay pacientes" hint="Cargá el primero con 'Nuevo paciente'." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr><th>Paciente</th><th>DNI</th><th>Edad</th><th>Género</th><th></th></tr>
              </thead>
              <tbody>
                {visibles.map((p) => (
                  <tr key={p.id}>
                    <td>
                      <div className="row !gap-2.5">
                        <span className="avatar h-[34px] w-[34px] text-xs">{iniciales(p.nombre, p.apellido)}</span>
                        <span className="td-strong">{p.nombre} {p.apellido}</span>
                      </div>
                    </td>
                    <td className="mono">{p.dni}</td>
                    <td>{calcularEdad(p.fechaNacimiento) ?? "—"}</td>
                    <td>{generoLabel[p.genero]}</td>
                    <td className="table-actions">
                      <button className="btn-icon" title="Editar" onClick={() => setEditing(p)}><IconEdit size={17} /></button>
                      <button className="btn-icon text-danger" title="Eliminar" onClick={() => setToDelete(p)}><IconTrash size={17} /></button>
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
        <PacienteFormModal
          paciente={editing}
          onClose={() => { setCreating(false); setEditing(null); }}
          onSaved={() => {
            setCreating(false);
            setEditing(null);
            pacientes.reload();
            toast.success(editing ? "Paciente actualizado" : "Paciente creado");
          }}
        />
      )}

      {toDelete && (
        <ConfirmDialog
          title="Eliminar paciente"
          message={`¿Eliminar a ${toDelete.nombre} ${toDelete.apellido}? Se borrará también su usuario de acceso.`}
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
 * Modal reutilizable de alta/edición de pacientes.
 * En el alta exige email y contraseña porque también crea el usuario
 * de acceso; en la edición sólo se editan los datos del paciente.
 */
function PacienteFormModal({
  paciente,
  onClose,
  onSaved,
}: {
  paciente: Paciente | null;
  onClose: () => void;
  onSaved: () => void;
}) {
  const isEdit = !!paciente;
  const [form, setForm] = useState<Paciente>(
    paciente ?? {
      nombre: "", apellido: "", dni: "", genero: "FEMENINO",
      fechaNacimiento: "", telefono: "", alergias: "", medicacion: "",
      peso: null, altura: null,
    },
  );
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const set = <K extends keyof Paciente>(k: K, v: Paciente[K]) => setForm((f) => ({ ...f, [k]: v }));

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setBusy(true);

    if (isEdit && paciente?.id) {
      try {
        await pacientesApi.actualizar(paciente.id, form);
        onSaved();
      } catch (err) {
        setError(err instanceof ApiError ? err.message : "No se pudo guardar.");
      } finally {
        setBusy(false);
      }
      return;
    }

    // Alta: crear usuario -> paciente -> historia (con limpieza si falla).
    let usuarioId: number | undefined;
    try {
      const usuario = await usuariosApi.crear({ email: email.trim(), password, rol: "PACIENTE" });
      usuarioId = usuario.id;
      const creado = await pacientesApi.crear({ ...form, usuarioId });
      if (creado.id) {
        await historiasApi
          .crearParaPaciente(creado.id, { fechaCreacion: hoyISO(), observacionGeneral: "Historia abierta en el alta." })
          .catch(() => undefined);
      }
      onSaved();
    } catch (err) {
      if (usuarioId) await usuariosApi.eliminar(usuarioId).catch(() => undefined);
      setError(err instanceof ApiError ? err.message : "No se pudo crear el paciente.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal
      title={isEdit ? "Editar paciente" : "Nuevo paciente"}
      size="lg"
      onClose={onClose}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>Cancelar</button>
          <button className="btn btn-primary" form="paciente-form" type="submit" disabled={busy}>
            {busy ? "Guardando..." : isEdit ? "Guardar cambios" : "Crear paciente"}
          </button>
        </>
      }
    >
      <form id="paciente-form" onSubmit={submit}>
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

        <h4 className="mb-2.5 text-primary-dark">Datos del paciente</h4>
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
          <Field label="Fecha de nacimiento">
            <TextInput type="date" value={form.fechaNacimiento ?? ""} onChange={(e) => set("fechaNacimiento", e.target.value || null)} />
          </Field>
          <Field label="Teléfono">
            <TextInput value={form.telefono ?? ""} onChange={(e) => set("telefono", e.target.value)} />
          </Field>
          <Field label="Peso (kg)">
            <TextInput type="number" step="0.1" value={form.peso ?? ""} onChange={(e) => set("peso", e.target.value ? Number(e.target.value) : null)} />
          </Field>
          <Field label="Alergias" full>
            <TextInput value={form.alergias ?? ""} onChange={(e) => set("alergias", e.target.value)} />
          </Field>
          <Field label="Medicación" full>
            <TextInput value={form.medicacion ?? ""} onChange={(e) => set("medicacion", e.target.value)} />
          </Field>
        </div>
      </form>
    </Modal>
  );
}
