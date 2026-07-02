import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ApiError, type Genero } from "@/shared/api";
import { ErrorAlert, Field, TextInput, Select } from "@/shared/ui";
import { GENEROS, generoLabel } from "@/shared/lib";
import { useAuth } from "@/features/auth/session";

/**
 * Formulario de alta pública de paciente.
 *
 * Valida la contraseña en el cliente (longitud mínima y coincidencia con
 * la confirmación) y llama al endpoint `/auth/register` del backend, que
 * crea de forma atómica el usuario (rol PACIENTE), el paciente y su
 * historia clínica, devolviendo además los tokens JWT para hacer
 * auto-login y mandar al usuario directo a su portal.
 *
 * La página `RegisterPage` lo monta dentro del layout de bienvenida.
 */
export function RegisterForm() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    nombre: "",
    apellido: "",
    dni: "",
    genero: "FEMENINO" as Genero,
    fechaNacimiento: "",
    telefono: "",
    email: "",
    password: "",
    passwordConfirm: "",
  });
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const set = (k: keyof typeof form, v: string) => setForm((f) => ({ ...f, [k]: v }));

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);

    // Validaciones de contraseña antes de enviar al backend.
    if (form.password.length < 8) {
      setError("La contraseña debe tener al menos 8 caracteres.");
      return;
    }
    if (form.password !== form.passwordConfirm) {
      setError("Las contraseñas no coinciden.");
      return;
    }

    setBusy(true);

    try {
      // El backend crea usuario (rol PACIENTE) + paciente + historia clínica de
      // forma atómica y devuelve los tokens (auto-login).
      await register({
        nombre: form.nombre.trim(),
        apellido: form.apellido.trim(),
        dni: form.dni.trim(),
        genero: form.genero,
        fechaNacimiento: form.fechaNacimiento || null,
        telefono: form.telefono || null,
        email: form.email.trim(),
        password: form.password,
      });
      navigate("/paciente", { replace: true });
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "No se pudo completar el registro.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="login-form" onSubmit={submit}>
      <h3>Registro de paciente</h3>
      <p className="sub">Completá tus datos para crear tu cuenta.</p>

      {error && <ErrorAlert message={error} />}

      <div className="form-grid">
        <Field label="Nombre" required>
          <TextInput placeholder="Ej.: María" value={form.nombre} onChange={(e) => set("nombre", e.target.value)} required />
        </Field>
        <Field label="Apellido" required>
          <TextInput placeholder="Ej.: González" value={form.apellido} onChange={(e) => set("apellido", e.target.value)} required />
        </Field>
        <Field label="DNI" required>
          <TextInput placeholder="Ej.: 12345678" value={form.dni} onChange={(e) => set("dni", e.target.value)} required />
        </Field>
        <Field label="Género" required>
          <Select value={form.genero} onChange={(e) => set("genero", e.target.value)}>
            {GENEROS.map((g) => (
              <option key={g} value={g}>
                {generoLabel[g]}
              </option>
            ))}
          </Select>
        </Field>
        <Field label="Fecha de nacimiento">
          <TextInput type="date" value={form.fechaNacimiento} onChange={(e) => set("fechaNacimiento", e.target.value)} />
        </Field>
        <Field label="Teléfono" hint="Solo números, sin el signo '+'. Ej.: 542611234567">
          <TextInput placeholder="Ej.: 542611234567" value={form.telefono} onChange={(e) => set("telefono", e.target.value)} />
        </Field>
        <Field label="Email" required full>
          <TextInput type="email" placeholder="Ej.: maria.gonzalez@correo.com" value={form.email} onChange={(e) => set("email", e.target.value)} required />
        </Field>
        <Field label="Contraseña" required full hint="Mínimo 8 caracteres.">
          <TextInput type="password" placeholder="Mínimo 8 caracteres" minLength={8} value={form.password} onChange={(e) => set("password", e.target.value)} required />
        </Field>
        <Field label="Repetir contraseña" required full hint="Debe coincidir con la contraseña anterior.">
          <TextInput type="password" placeholder="Repetí la contraseña" minLength={8} value={form.passwordConfirm} onChange={(e) => set("passwordConfirm", e.target.value)} required />
        </Field>
      </div>

      <button className="btn btn-primary btn-block" type="submit" disabled={busy}>
        {busy ? "Creando cuenta..." : "Crear cuenta"}
      </button>

      <p className="mt-[18px] text-center text-sm text-muted">
        ¿Ya tenés cuenta? <Link to="/login">Iniciá sesión</Link>
      </p>
    </form>
  );
}
