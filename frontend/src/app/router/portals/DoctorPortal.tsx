import { Navigate, Route, Routes } from "react-router-dom";
import { AppShell, type NavItem } from "@/widgets/app-shell";
import {
  IconDashboard,
  IconCalendar,
  IconUsers,
  IconFile,
} from "@/shared/ui/icons";
import { DoctorDashboardPage } from "@/pages/doctor/dashboard";
import { DoctorAgendaPage } from "@/pages/doctor/agenda";
import { DoctorPatientsPage } from "@/pages/doctor/patients";
import { DoctorPendingPage } from "@/pages/doctor/pending";

// Ítems del sidebar del portal médico.
const nav: NavItem[] = [
  { to: "/medico", label: "Inicio", icon: <IconDashboard size={20} />, end: true },
  { to: "/medico/agenda", label: "Mi Agenda", icon: <IconCalendar size={20} /> },
  { to: "/medico/pacientes", label: "Pacientes", icon: <IconUsers size={20} /> },
  { to: "/medico/pendientes", label: "Pendientes", icon: <IconFile size={20} /> },
];

/**
 * Portal del rol MEDICO.
 *
 * Layout estándar + sub-router con las páginas propias del profesional:
 * dashboard del día, agenda completa por fecha, listado de pacientes y
 * estudios pendientes de informe.
 */
export function DoctorPortal() {
  return (
    <AppShell nav={nav} roleLabel="Personal Médico">
      <Routes>
        <Route path="/" element={<DoctorDashboardPage />} />
        <Route path="agenda" element={<DoctorAgendaPage />} />
        <Route path="pacientes" element={<DoctorPatientsPage />} />
        <Route path="pendientes" element={<DoctorPendingPage />} />
        <Route path="*" element={<Navigate to="/medico" replace />} />
      </Routes>
    </AppShell>
  );
}
