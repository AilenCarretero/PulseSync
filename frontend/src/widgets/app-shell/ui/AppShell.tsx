import { useState, type ReactNode } from "react";
import { Sidebar } from "./Sidebar";
import { Topbar } from "./Topbar";
import type { NavItem } from "../model/types";

interface AppShellProps {
  nav: NavItem[];
  roleLabel: string;
  children: ReactNode;
}

/**
 * Layout principal de los portales privados (paciente / médico / admin).
 *
 * Compone `Sidebar` + `Topbar` + un área central donde se renderizan las
 * páginas del portal (vienen como `children` desde el portal que lo monta).
 * Mantiene el estado de "sidebar abierto en mobile" y lo cierra
 * automáticamente al navegar a otra opción del menú.
 */
export function AppShell({ nav, roleLabel, children }: AppShellProps) {
  const [open, setOpen] = useState(false);

  return (
    <div className="app-shell">
      <Sidebar
        nav={nav}
        roleLabel={roleLabel}
        open={open}
        onItemClick={() => setOpen(false)}
      />

      <div className="main">
        <Topbar onToggleSidebar={() => setOpen((o) => !o)} />
        <main className="content">{children}</main>
      </div>
    </div>
  );
}
