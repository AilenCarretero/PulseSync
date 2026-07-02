import { useEffect, useState, type FormEvent } from "react";
import { useAuth } from "@/features/auth/session";
import { ApiError, type Genero } from "@/shared/api";
import {
  ErrorAlert,
  Field,
  Loading,
  Select,
  TextInput,
  useToast,
} from "@/shared/ui";
import { useAsync, calcularEdad, generoLabel, GENEROS } from "@/shared/lib";
import { pacientesApi, type Paciente } from "@/entities/patient";

/**
 * Pantalla "Mi Perfil" del paciente.
 *
 * Carga sus datos personales y clínicos básicos y le permite editarlos
 * (nombre, contacto, peso/altura, alergias, medicación). A la derecha
 * muestra una tarjeta-resumen con avatar, edad calculada y datos clave.
 * El email no se edita acá: pertenece al usuario de acceso y se gestiona
 * desde el flujo de autenticación.
 */
export function PatientProfilePage() {
  const { user } = useAuth();
  const pacienteId = user?.pacienteId ?? 0;
  const toast = useToast();

  const { data, loading, error, reload } = useAsync<Paciente>(
    () => pacientesApi.buscarPorId(pacienteId),
    [pacienteId],
  );

  const [form, setForm] = useState<Paciente | null>(null);
  const [busy, setBusy] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);

  useEffect(() => {
    if (data) setForm(data);
  }, [data]);

  const set = (k: keyof Paciente, v: string | number | null) =>
    setForm((f) => (f ? { ...f, [k]: v } : f));

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    if (!form?.id) return;
    setFormError(null);
    setBusy(true);
    try {
      await pacientesApi.actualizar(form.id, form);
      toast.success("Perfil actualizado", "Tus datos se guardaron correctamente.");
      reload();
    } catch (err) {
      setFormError(err instanceof ApiError ? err.message : "No se pudieron guardar los cambios.");
    } finally {
      setBusy(false);
    }
  };

  if (loading) return <Loading />;
  if (error) return <div className="card card-pad"><ErrorAlert message={error} /></div>;
  if (!form) return null;

  const edad = calcularEdad(form.fechaNacimiento);

  return (
    <>
      <div className="page-head">
        <h2>Mi Perfil</h2>
        <p>Mantené tus datos personales y clínicos actualizados.</p>
      </div>

      <div className="grid [grid-template-columns:minmax(0,2fr)_minmax(240px,1fr)]">
        <form className="card card-pad" onSubmit={submit}>
          {formError && <ErrorAlert message={formError} />}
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
                {GENEROS.map((g) => (
                  <option key={g} value={g}>{generoLabel[g]}</option>
                ))}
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
            <Field label="Altura (m)">
              <TextInput type="number" step="0.01" value={form.altura ?? ""} onChange={(e) => set("altura", e.target.value ? Number(e.target.value) : null)} />
            </Field>
            <Field label="Alergias" full>
              <TextInput value={form.alergias ?? ""} onChange={(e) => set("alergias", e.target.value)} />
            </Field>
            <Field label="Medicación actual" full>
              <TextInput value={form.medicacion ?? ""} onChange={(e) => set("medicacion", e.target.value)} />
            </Field>
          </div>
          <div className="row justify-end">
            <button className="btn btn-primary" type="submit" disabled={busy}>
              {busy ? "Guardando..." : "Guardar cambios"}
            </button>
          </div>
        </form>

        <div className="card card-pad self-start">
          <div className="mb-3.5 text-center">
            <span className="avatar avatar-lg mx-auto mb-2.5 flex">
              {(form.nombre?.[0] ?? "") + (form.apellido?.[0] ?? "")}
            </span>
            <h3>{form.nombre} {form.apellido}</h3>
            <p className="text-muted text-sm">{user?.email}</p>
          </div>
          <div className="info-row"><span className="k">DNI</span><span className="v">{form.dni}</span></div>
          <div className="info-row"><span className="k">Edad</span><span className="v">{edad != null ? `${edad} años` : "—"}</span></div>
          <div className="info-row"><span className="k">Género</span><span className="v">{generoLabel[form.genero]}</span></div>
        </div>
      </div>
    </>
  );
}
