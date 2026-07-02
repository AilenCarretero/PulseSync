import { LoginForm } from "@/features/auth/login-form";

/**
 * Página de inicio de sesión.
 *
 * Arma el layout de bienvenida (panel izquierdo con el logo de Latidos Cuyanos)
 * e incrusta el `LoginForm` (que tiene toda la lógica). Se renderiza en la ruta
 * `/login` cuando no hay sesión activa.
 */
export function LoginPage() {
  return (
    <div className="login-page">
      <div className="login-card">
        <div
          className="login-aside"
          style={{
            background: "#ffffff",
            alignItems: "center",
            justifyContent: "center",
            textAlign: "center",
          }}
        >
          <img
            src="/latidos-cuyanos-logo.png"
            alt="Latidos Cuyanos"
            style={{ width: "78%", maxWidth: 300, height: "auto" }}
          />
        </div>

        <LoginForm />
      </div>
    </div>
  );
}
