import { Navigate, Route, Routes } from "react-router-dom";
import { AppShell, type NavItem } from "@/widgets/app-shell";
import {
  IconDashboard,
  IconCalendar,
  IconClock,
  IconUsers,
  IconStethoscope,
  IconReports,
} from "@/shared/ui/icons";
import { AdminDashboardPage } from "@/pages/admin/dashboard";
import { AdminTurnosPage } from "@/pages/admin/appointments";
import { AdminCalendarPage } from "@/pages/admin/calendar";
import { AdminPacientesPage } from "@/pages/admin/patients";
import { AdminMedicosPage } from "@/pages/admin/doctors";
import { AdminTarifasPage } from "@/pages/admin/pricing";

// Ítems del sidebar del portal de administración.
const nav: NavItem[] = [
  { to: "/admin", label: "Dashboard", icon: <IconDashboard size={20} />, end: true },
  { to: "/admin/calendario", label: "Calendario", icon: <IconCalendar size={20} /> },
  { to: "/admin/turnos", label: "Turnos", icon: <IconClock size={20} /> },
  { to: "/admin/pacientes", label: "Pacientes", icon: <IconUsers size={20} /> },
  { to: "/admin/medicos", label: "Médicos", icon: <IconStethoscope size={20} /> },
  { to: "/admin/tarifas", label: "Precios", icon: <IconReports size={20} /> },
];

/**
 * Portal del rol ADMIN.
 *
 * Layout estándar + sub-router con las páginas de gestión: dashboard con
 * KPIs operativos, ABM de turnos, ABM de pacientes y ABM de médicos
 * (incluye días y horarios de atención).
 */
export function AdminPortal() {
  return (
    <AppShell nav={nav} roleLabel="Administración">
      <Routes>
        <Route path="/" element={<AdminDashboardPage />} />
        <Route path="calendario" element={<AdminCalendarPage />} />
        <Route path="turnos" element={<AdminTurnosPage />} />
        <Route path="pacientes" element={<AdminPacientesPage />} />
        <Route path="medicos" element={<AdminMedicosPage />} />
        <Route path="tarifas" element={<AdminTarifasPage />} />
        <Route path="*" element={<Navigate to="/admin" replace />} />
      </Routes>
    </AppShell>
  );
}
