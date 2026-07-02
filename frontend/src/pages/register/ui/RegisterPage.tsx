import { APP_NAME } from "@/shared/config";
import { IconHeart } from "@/shared/ui/icons";
import { RegisterForm } from "@/features/auth/register-form";

/**
 * Página de alta pública de paciente.
 *
 * Mismo patrón que `LoginPage`: layout de bienvenida + el `RegisterForm`
 * con toda la lógica. Se monta en la ruta `/registro`.
 */
export function RegisterPage() {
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
          <h2>Creá tu cuenta de paciente</h2>
          <p>Gestioná tus turnos, accedé a tus estudios y seguí tu historia clínica en un solo lugar.</p>
        </div>

        <RegisterForm />
      </div>
    </div>
  );
}
