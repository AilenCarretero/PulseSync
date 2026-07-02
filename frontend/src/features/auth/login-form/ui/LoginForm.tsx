import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ApiError } from "@/shared/api";
import { ErrorAlert } from "@/shared/ui";
import { IconLogin, IconEye, IconEyeOff } from "@/shared/ui/icons";
import { useAuth, homePathForRol } from "@/features/auth/session";

// Credenciales internas de demostración (referencia para QA):
//   PACIENTE → ricardo.mendoza@mail.com / paciente123
//   MEDICO   → marta.gomez@latidoscuyano.com / medico123
//   ADMIN    → admin@latidoscuyano.com / admin123
// Las cuentas las sigue cargando el DataSeeder del backend, pero ya NO se
// muestran en pantalla (decisión de producto: no exponer los accesos demo
// en el login público).

/**
 * Formulario de inicio de sesión.
 *
 * Encapsula UI + lógica: maneja email/password, mostrar/ocultar
 * contraseña, errores devueltos por la API y, tras un login exitoso,
 * redirige al portal correspondiente según el rol. La página `LoginPage`
 * lo monta dentro del layout de bienvenida.
 */
export function LoginForm() {
  const { login } = useAuth();
  const navigate = useNavigate();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPass, setShowPass] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setBusy(true);
    try {
      const res = await login(email.trim(), password);
      navigate(homePathForRol(res.rol), { replace: true });
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "No se pudo iniciar sesión.");
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="login-form" onSubmit={submit}>
      <h3>Bienvenido</h3>
      <p className="sub">Por favor, ingrese sus credenciales para continuar.</p>

      {error && <ErrorAlert message={error} />}

      <div className="field">
        <label>Email</label>
        <input
          className="input"
          type="email"
          autoComplete="username"
          placeholder="ejemplo@correo.com"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
      </div>

      <div className="field">
        <label>Contraseña</label>
        <div className="input-group">
          <input
            className="input"
            type={showPass ? "text" : "password"}
            autoComplete="current-password"
            placeholder="••••••••"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <button
            type="button"
            className="toggle-eye"
            onClick={() => setShowPass((s) => !s)}
            aria-label={showPass ? "Ocultar contraseña" : "Mostrar contraseña"}
          >
            {showPass ? <IconEyeOff size={18} /> : <IconEye size={18} />}
          </button>
        </div>
        <p className="mt-1.5 text-right text-sm">
          <Link to="/recuperar-contrasena">¿Olvidaste tu contraseña?</Link>
        </p>
      </div>

      <button className="btn btn-primary btn-block" type="submit" disabled={busy}>
        {busy ? "Ingresando..." : (<>Iniciar Sesión <IconLogin size={18} /></>)}
      </button>

      <p className="mt-[18px] text-center text-sm text-muted">
        ¿No tenés cuenta? <Link to="/registro">Registrate aquí</Link>
      </p>
    </form>
  );
}
