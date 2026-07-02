import { useState, type FormEvent } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { APP_NAME } from "@/shared/config";
import { ApiError } from "@/shared/api";
import { ErrorAlert } from "@/shared/ui";
import { IconHeart, IconLogin, IconEye, IconEyeOff } from "@/shared/ui/icons";
import { authApi } from "@/features/auth/session";

/**
 * Página pública del paso 2 del flujo "olvidé mi contraseña".
 *
 * Se llega desde el enlace enviado por email
 * (`/restablecer-contrasena?token=...`). Valida que la nueva contraseña
 * cumpla los requisitos mínimos y la envía junto con el token a
 * `POST /auth/reset-password`. Cubre los tres escenarios posibles:
 * token ausente, error del backend (token vencido / inválido) y éxito.
 */
export function ResetPasswordPage() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get("token") ?? "";

  const [password, setPassword] = useState("");
  const [confirmacion, setConfirmacion] = useState("");
  const [showPass, setShowPass] = useState(false);
  const [busy, setBusy] = useState(false);
  const [exito, setExito] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Si el usuario llegó a la URL sin token, no hay nada que hacer.
  const tokenAusente = token.trim().length === 0;

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);

    if (password.length < 6) {
      setError("La contraseña debe tener al menos 6 caracteres.");
      return;
    }
    if (password !== confirmacion) {
      setError("Las contraseñas no coinciden.");
      return;
    }

    setBusy(true);
    try {
      await authApi.restablecerPassword(token, password);
      setExito(true);
    } catch (err) {
      const mensaje =
        err instanceof ApiError
          ? err.message
          : "No se pudo restablecer la contraseña. Intentá nuevamente en unos minutos.";
      setError(mensaje);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-aside">
          <div className="brand-mark">
            <span className="mark">
              <IconHeart size={22} />
            </span>
            {APP_NAME}
          </div>
          <h2>Elegí una nueva contraseña</h2>
          <p>
            Por seguridad, definí una contraseña que no hayas usado antes y
            guardala en un lugar seguro.
          </p>
        </div>

        <form className="login-form" onSubmit={submit}>
          <h3>Restablecer contraseña</h3>
          <p className="sub">
            Ingresá tu nueva contraseña para acceder nuevamente al portal.
          </p>

          {error && <ErrorAlert message={error} />}

          {tokenAusente ? (
            <div className="card card-pad text-center">
              <p>
                El enlace de restablecimiento es inválido o está incompleto.
              </p>
              <p className="mt-3 text-sm text-muted">
                Solicitá uno nuevo desde la opción "¿Olvidaste tu contraseña?".
              </p>
              <Link
                to="/recuperar-contrasena"
                className="btn btn-primary btn-block mt-4"
              >
                Solicitar un nuevo enlace
              </Link>
            </div>
          ) : exito ? (
            <div className="card card-pad text-center">
              <p>Tu contraseña se actualizó correctamente.</p>
              <p className="mt-3 text-sm text-muted">
                Ya podés iniciar sesión con tus nuevos datos.
              </p>
              <Link to="/login" className="btn btn-primary btn-block mt-4">
                Ir al inicio de sesión <IconLogin size={18} />
              </Link>
            </div>
          ) : (
            <>
              <div className="field">
                <label>Nueva contraseña</label>
                <div className="input-group">
                  <input
                    className="input"
                    type={showPass ? "text" : "password"}
                    autoComplete="new-password"
                    placeholder="••••••••"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    minLength={6}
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
              </div>

              <div className="field">
                <label>Confirmar contraseña</label>
                <input
                  className="input"
                  type={showPass ? "text" : "password"}
                  autoComplete="new-password"
                  placeholder="••••••••"
                  value={confirmacion}
                  onChange={(e) => setConfirmacion(e.target.value)}
                  minLength={6}
                  required
                />
              </div>

              <button
                className="btn btn-primary btn-block"
                type="submit"
                disabled={busy}
              >
                {busy ? "Actualizando..." : "Actualizar contraseña"}
              </button>

              <p className="mt-[18px] text-center text-sm text-muted">
                ¿Recordaste tu contraseña? <Link to="/login">Iniciá sesión</Link>
              </p>
            </>
          )}
        </form>
      </div>
    </div>
  );
}
