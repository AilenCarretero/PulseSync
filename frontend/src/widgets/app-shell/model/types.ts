import type { ReactNode } from "react";

/**
 * Ítem de navegación del sidebar.
 * Cada portal (paciente, médico, admin) arma su propio array de `NavItem`
 * y se lo pasa al `<AppShell>`.
 */
export interface NavItem {
  to: string;
  label: string;
  icon: ReactNode;
  end?: boolean;
}
