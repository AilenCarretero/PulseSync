import { useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import { APP_NAME } from "@/shared/config";
import { ErrorAlert } from "@/shared/ui";
import { IconHeart, IconLogin } from "@/shared/ui/icons";
import { authApi } from "@/features/auth/session";
import { ApiError } from "@/shared/api";

/**
 * Página pública del paso 1 del flujo "olvidé mi contraseña".
 *
 * Pide el email del usuario y dispara el envío del enlace de recuperación
 * a través de `POST /auth/forgot-password`. El backend responde 204
 * siempre (sin revelar si el email existe) y, si corresponde, envía por
 * mail el token de reseteo. Tras el envío se muestra una pantalla de
 * confirmación con consejos (revisar spam).
 */
export function PasswordRecoveryPage() {
  const [email, setEmail] = useState("");
  const [busy, setBusy] = useState(false);
  const [enviado, setEnviado] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setBusy(true);
    try {
      await authApi.solicitarRestablecimiento(email.trim());
      setEnviado(true);
    } catch (err) {
      const mensaje =
        err instanceof ApiError
          ? err.message
          : "No se pudo procesar la solicitud. Intentá nuevamente en unos minutos.";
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
          <h2>¿Olvidaste tu contraseña?</h2>
          <p>
            Ingresá tu email registrado y te enviaremos un enlace para
            restablecer tu contraseña de forma segura.
          </p>
        </div>

        <form className="login-form" onSubmit={submit}>
          <h3>Restablecer contraseña</h3>
          <p className="sub">
            Te enviaremos las instrucciones a tu correo electrónico.
          </p>

          {error && <ErrorAlert message={error} />}

          {enviado ? (
            <div className="card card-pad text-center">
              <p>
                Si el email <strong>{email}</strong> está registrado, recibirás
                un correo con un enlace para restablecer tu contraseña.
              </p>
              <p className="mt-3 text-sm text-muted">
                Revisá tu bandeja de entrada y tu carpeta de spam.
              </p>
              <Link to="/login" className="btn btn-primary btn-block mt-4">
                Volver al inicio de sesión <IconLogin size={18} />
              </Link>
            </div>
          ) : (
            <>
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

              <button
                className="btn btn-primary btn-block"
                type="submit"
                disabled={busy}
              >
                {busy ? "Enviando..." : "Enviar enlace"}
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
