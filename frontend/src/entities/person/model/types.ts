import type { Genero } from "@/shared/api";

// Persona: abstracción común para Paciente y Médico, devuelta por algunos
// endpoints del backend (PersonaController).
export interface Persona {
  id?: number;
  nombre: string;
  apellido: string;
  telefono?: string | null;
  dni: string;
  fechaNacimiento?: string | null;
  genero: Genero;
  usuarioId?: number | null;
  direccionId?: number | null;
  tipo?: string;
}
