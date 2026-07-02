import { Navigate, Route, Routes } from "react-router-dom";
import { AppShell, type NavItem } from "@/widgets/app-shell";
import {
  IconDashboard,
  IconCalendar,
  IconRecords,
  IconSettings,
} from "@/shared/ui/icons";
import { PatientDashboardPage } from "@/pages/patient/dashboard";
import { PatientAppointmentsPage } from "@/pages/patient/appointments";
import { PatientHistoryPage } from "@/pages/patient/history";
import { PatientProfilePage } from "@/pages/patient/profile";

// Ítems del sidebar del portal paciente.
const nav: NavItem[] = [
  { to: "/paciente", label: "Inicio", icon: <IconDashboard size={20} />, end: true },
  { to: "/paciente/turnos", label: "Mis Turnos", icon: <IconCalendar size={20} /> },
  { to: "/paciente/historia", label: "Historia Clínica", icon: <IconRecords size={20} /> },
  { to: "/paciente/perfil", label: "Mi Perfil", icon: <IconSettings size={20} /> },
];

/**
 * Portal del rol PACIENTE.
 *
 * Monta el layout estándar (sidebar + topbar) con la navegación propia del
 * paciente y un sub-router con sus páginas: dashboard, turnos, historia
 * clínica y perfil. Cualquier ruta no reconocida dentro del portal redirige
 * al dashboard.
 */
export function PatientPortal() {
  return (
    <AppShell nav={nav} roleLabel="Paciente">
      <Routes>
        <Route path="/" element={<PatientDashboardPage />} />
        <Route path="turnos" element={<PatientAppointmentsPage />} />
        <Route path="historia" element={<PatientHistoryPage />} />
        <Route path="perfil" element={<PatientProfilePage />} />
        <Route path="*" element={<Navigate to="/paciente" replace />} />
      </Routes>
    </AppShell>
  );
}
