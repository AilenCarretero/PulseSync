/**
 * Sidebar de los portales privados.
 *
 * Muestra el branding del centro, el menú de navegación recibido del
 * portal padre (resaltando el ítem activo) y un bloque inferior con los
 * datos del usuario logueado (avatar con iniciales + nombre + rol).
 *
 * En mobile se oculta por defecto y se abre con el botón hamburguesa del
 * topbar (`open=true` aplica la clase `.open` que la trae a pantalla).
 */
import { NavLink } from "react-router-dom";
import { useAuth } from "@/features/auth/session";
import { APP_NAME, APP_SUBTITLE } from "@/shared/config";
import { iniciales } from "@/shared/lib";
import { IconPulse } from "@/shared/ui/icons";
import type { NavItem } from "../model/types";

interface SidebarProps {
  nav: NavItem[];
  roleLabel: string;
  open: boolean;
  onItemClick: () => void;
}

export function Sidebar({ nav, roleLabel, open, onItemClick }: SidebarProps) {
  const { user } = useAuth();

  const displayName =
    user?.nombre || user?.apellido
      ? `${user?.nombre ?? ""} ${user?.apellido ?? ""}`.trim()
      : "Administración";

  return (
    <aside className={`sidebar ${open ? "open" : ""}`}>
      <div className="sidebar-brand">
        <h1 className="flex items-center gap-[9px]">
          <IconPulse size={22} /> {APP_NAME}
        </h1>
        <span>{APP_SUBTITLE}</span>
      </div>

      <nav className="sidebar-nav">
        {nav.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.end}
            className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
            onClick={onItemClick}
          >
            {item.icon}
            {item.label}
          </NavLink>
        ))}
      </nav>

      <div className="sidebar-user">
        <span className="avatar">{iniciales(user?.nombre, user?.apellido) || "AD"}</span>
        <div className="sidebar-user-info">
          <strong>{displayName}</strong>
          <span>{roleLabel}</span>
        </div>
      </div>
    </aside>
  );
}
