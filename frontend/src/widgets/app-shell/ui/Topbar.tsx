/**
 * Topbar de los portales privados.
 *
 * Contiene la búsqueda global (conectada al `SearchContext` para que las
 * páginas filtren su contenido en tiempo real), los accesos rápidos
 * (notificaciones, ayuda) y el botón de cerrar sesión, que delega en el
 * `useAuth` y luego redirige al login.
 *
 * En mobile incluye el botón hamburguesa que abre/cierra el sidebar.
 */
import { useNavigate } from "react-router-dom";
import { useAuth } from "@/features/auth/session";
import { NotificationsBell } from "@/features/notifications/NotificationsBell";
import { IconLogout } from "@/shared/ui/icons";

interface TopbarProps {
  onToggleSidebar: () => void;
}

export function Topbar({ onToggleSidebar }: TopbarProps) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  return (
    <header className="topbar">
      <button
        className="btn-icon hidden max-[720px]:inline-flex"
        onClick={onToggleSidebar}
        aria-label="Abrir menú"
      >
        ☰
      </button>
      <span className="spacer" />
      <div className="topbar-actions">
        {user?.rol === "PACIENTE" && <NotificationsBell />}
        <button className="btn btn-ghost btn-sm" onClick={handleLogout}>
          <IconLogout size={17} /> Salir
        </button>
      </div>
    </header>
  );
}
