/**
 * Helpers de formato y cálculo de fechas/horas.
 *
 * El backend trabaja con strings ISO (`yyyy-MM-dd` para fechas y
 * `HH:mm:ss` para horas). Acá parseamos esos strings manualmente porque
 * usar `new Date("yyyy-MM-dd")` los interpreta como UTC y produce
 * corrimientos de un día según la zona horaria del navegador.
 *
 * El módulo expone formateadores legibles en español ("15 nov 2024",
 * "Lunes, 15 de noviembre"), conversores entre formatos, suma de días y
 * utilidades de negocio (edad a partir de la fecha de nacimiento, si un
 * turno está en el futuro, etc.).
 */

const MESES = [
  "ene", "feb", "mar", "abr", "may", "jun",
  "jul", "ago", "sep", "oct", "nov", "dic",
];

const MESES_LARGOS = [
  "enero", "febrero", "marzo", "abril", "mayo", "junio",
  "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
];

const DIAS = ["Domingo", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado"];

// "2024-11-15" -> partes numéricas, sin pasar por Date para no descontar horas.
function parseLocalDate(iso: string): { y: number; m: number; d: number } | null {
  const match = /^(\d{4})-(\d{2})-(\d{2})/.exec(iso);
  if (!match) return null;
  return { y: Number(match[1]), m: Number(match[2]), d: Number(match[3]) };
}

export function formatFecha(iso?: string | null): string {
  if (!iso) return "—";
  const parts = parseLocalDate(iso);
  if (!parts) return iso;
  return `${parts.d} ${MESES[parts.m - 1]} ${parts.y}`;
}

export function formatFechaLarga(iso?: string | null): string {
  if (!iso) return "—";
  const parts = parseLocalDate(iso);
  if (!parts) return iso;
  const date = new Date(parts.y, parts.m - 1, parts.d);
  return `${DIAS[date.getDay()]}, ${parts.d} de ${MESES_LARGOS[parts.m - 1]}`;
}

// "14:00:00" -> "14:00"
export function formatHora(iso?: string | null): string {
  if (!iso) return "—";
  const match = /^(\d{2}):(\d{2})/.exec(iso);
  return match ? `${match[1]}:${match[2]}` : iso;
}

// "2024-11-15T09:30:00" -> "15 nov 2024, 09:30"
export function formatFechaHora(iso?: string | null): string {
  if (!iso) return "—";
  const [fecha, hora] = iso.split("T");
  return `${formatFecha(fecha)}${hora ? `, ${formatHora(hora)}` : ""}`;
}

// Fecha de hoy en formato ISO "yyyy-MM-dd" (hora local).
export function hoyISO(): string {
  const d = new Date();
  const mm = String(d.getMonth() + 1).padStart(2, "0");
  const dd = String(d.getDate()).padStart(2, "0");
  return `${d.getFullYear()}-${mm}-${dd}`;
}

// Suma días a una fecha ISO y devuelve ISO.
export function sumarDiasISO(iso: string, dias: number): string {
  const parts = parseLocalDate(iso);
  if (!parts) return iso;
  const date = new Date(parts.y, parts.m - 1, parts.d);
  date.setDate(date.getDate() + dias);
  const mm = String(date.getMonth() + 1).padStart(2, "0");
  const dd = String(date.getDate()).padStart(2, "0");
  return `${date.getFullYear()}-${mm}-${dd}`;
}

// Edad a partir de la fecha de nacimiento ISO.
export function calcularEdad(iso?: string | null): number | null {
  if (!iso) return null;
  const parts = parseLocalDate(iso);
  if (!parts) return null;
  const hoy = new Date();
  let edad = hoy.getFullYear() - parts.y;
  const cumpleEsteAnio = new Date(hoy.getFullYear(), parts.m - 1, parts.d);
  if (hoy < cumpleEsteAnio) edad--;
  return edad;
}

// ¿La fecha+hora del turno es futura?
export function esFuturo(fechaISO: string, horaISO?: string | null): boolean {
  const parts = parseLocalDate(fechaISO);
  if (!parts) return false;
  const [h, m] = (horaISO ?? "00:00").split(":").map(Number);
  const fecha = new Date(parts.y, parts.m - 1, parts.d, h || 0, m || 0);
  return fecha.getTime() >= Date.now();
}
