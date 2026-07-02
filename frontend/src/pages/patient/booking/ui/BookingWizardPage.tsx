import { useMemo, useState, type ReactNode } from "react";
import { ApiError } from "@/shared/api";
import {
  Badge,
  EmptyState,
  ErrorAlert,
  Field,
  Loading,
  Modal,
  TextArea,
} from "@/shared/ui";
import {
  IconArrowRight,
  IconCalendar,
  IconCheck,
  IconClock,
  IconStethoscope,
} from "@/shared/ui/icons";
import {
  useAsync,
  formatFechaLarga,
  formatHora,
  hoyISO,
  sumarDiasISO,
} from "@/shared/lib";
import {
  turnosApi,
  tipoTurnoLabel,
  type TipoTurno,
} from "@/entities/appointment";
import type { Medico } from "@/entities/doctor";
import {
  disponibilidadesApi,
  type Disponibilidad,
  type DiaSemana,
  type SlotDisponible,
} from "@/entities/availability";
import {
  TIPOS_ESTUDIO,
  tipoEstudioLabel,
  type TipoEstudio,
} from "@/entities/study";
import { pagosApi, type MetodoPago } from "@/entities/payment";
import { tarifasApi } from "@/entities/tarifa";

type Step = 1 | 2 | 3 | 4;

// =============================================================================
//  BookingWizard — flujo de reserva en 4 pasos (con un sub-paso 1.1).
//   1)  Tipo de turno: CONSULTA o ESTUDIO          (tarjetas)
//   1.1) Si ESTUDIO, qué estudio                   (botones, sólo para ESTUDIO)
//   2)  Médico + fecha + horario                   (todo en un mismo paso)
//   3)  Confirmación con motivo                    (textarea opcional)
//   4)  Método de pago                             (efectivo / mercado pago)
// =============================================================================

// Mapeo "qué especialidad realiza este tipo de estudio".
// Permite filtrar profesionales cuando el paciente elige un estudio puntual.
const ESPECIALIDADES_POR_ESTUDIO: Record<TipoEstudio, string[]> = {
  ELECTROCARDIOGRAMA: ["cardio", "clínic", "clinic"],
  ECODOPPLER: ["radio", "cardio", "ecograf"],
  ERGOMETRIA: ["cardio"],
  RADIOTORAX: ["radio", "diagnós", "diagnos"],
  ANALISIS: ["bioqu", "laborat"],
  RMCARDIACA: ["radio", "imag"],
  TCCARDIACA: ["radio", "imag"],
  HOLTER: ["cardio"],
  MAPA: ["cardio", "clínic", "clinic"],
};

// Keywords que identifican profesionales que sólo realizan estudios
// (técnicos, radiólogos, bioquímicos). Se usa para excluirlos del listado
// cuando el paciente selecciona CONSULTA.
const KEYWORDS_SOLO_ESTUDIO = ["radio", "bioqu", "técn", "tecn", "imag", "laborat"];

function especialidadIncluye(esp: string | null | undefined, kws: string[]) {
  const e = (esp ?? "").toLowerCase();
  return kws.some((k) => e.includes(k));
}

function filtrarMedicos(
  medicos: Medico[],
  tipo: TipoTurno | null,
  tipoEstudio: TipoEstudio | null,
): Medico[] {
  if (!tipo) return medicos;
  if (tipo === "ESTUDIO") {
    if (!tipoEstudio) return medicos;
    return medicos.filter((m) =>
      especialidadIncluye(m.especializacion, ESPECIALIDADES_POR_ESTUDIO[tipoEstudio]),
    );
  }
  // CONSULTA o CONTROL → excluimos profesionales que sólo hacen estudios.
  return medicos.filter((m) => !especialidadIncluye(m.especializacion, KEYWORDS_SOLO_ESTUDIO));
}

// Dado un ISO yyyy-MM-dd devuelve el día de la semana en formato DiaSemana
// (LUNES..VIERNES). Si cae sábado/domingo devuelve null.
const DIAS_BACKEND: (DiaSemana | null)[] = [
  null, "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", null,
];
function diaSemanaDeISO(iso: string): DiaSemana | null {
  const [y, m, d] = iso.split("-").map(Number);
  if (!y || !m || !d) return null;
  const dow = new Date(y, m - 1, d).getDay();
  return DIAS_BACKEND[dow] ?? null;
}

// Tipo interno para representar cada slot del grid (disponible o no).
type SlotGrid = {
  hora: string;            // HH:mm:ss
  duracionMinutos: number; // duración del slot según la franja del médico
  disponible: boolean;
};

// A partir de las disponibilidades del médico y los slots libres recibidos,
// genera el grid completo con flag de disponibilidad (los ocupados/sin franja
// quedan en gris).
function construirGrid(
  fecha: string,
  disponibilidades: Disponibilidad[],
  libres: SlotDisponible[],
): SlotGrid[] {
  const dia = diaSemanaDeISO(fecha);
  if (!dia) return [];
  const franjas = disponibilidades.filter(
    (d) => d.activo !== false && d.diaSemana === dia,
  );
  const libresDelDia = new Set(
    libres.filter((s) => s.fecha === fecha).map((s) => s.hora),
  );
  const grid: SlotGrid[] = [];
  for (const f of franjas) {
    const [hi, mi] = f.horaInicio.split(":").map(Number);
    const [hf, mf] = f.horaFin.split(":").map(Number);
    let cursor = (hi || 0) * 60 + (mi || 0);
    const fin = (hf || 0) * 60 + (mf || 0);
    while (cursor + f.duracionTurno <= fin) {
      const h = String(Math.floor(cursor / 60)).padStart(2, "0");
      const m = String(cursor % 60).padStart(2, "0");
      const hora = `${h}:${m}:00`;
      grid.push({
        hora,
        duracionMinutos: f.duracionTurno,
        disponible: libresDelDia.has(hora),
      });
      cursor += f.duracionTurno;
    }
  }
  // Orden cronológico (por si hay varias franjas).
  grid.sort((a, b) => a.hora.localeCompare(b.hora));
  return grid;
}

// Métodos de pago que el wizard ofrece (mantiene el orden del boceto).
type MetodoPagoUI = "EFECTIVO" | "MERCADO_PAGO" | "TARJETA" | "TRANSFERENCIA";
const METODOS_PAGO: { id: MetodoPagoUI; label: string; disabled: boolean }[] = [
  { id: "EFECTIVO",      label: "Efectivo",     disabled: false },
  { id: "MERCADO_PAGO",  label: "Mercado Pago", disabled: false },
];

// MERCADO_PAGO no es un método de pago en el backend sino un proveedor: el pago
// online se persiste con el método QR. El proveedor (Mercado Pago) queda
// registrado aparte en la entidad Pago.
function metodoBackend(metodo: MetodoPagoUI): MetodoPago {
  switch (metodo) {
    case "EFECTIVO":
      return "EFECTIVO";
    case "TARJETA":
      return "TARJETA";
    case "TRANSFERENCIA":
      return "TRANSFERENCIA";
    case "MERCADO_PAGO":
    default:
      return "QR";
  }
}

// =============================================================================
export function BookingWizardPage({
  pacienteId,
  medicos,
  centroId,
  onClose,
  onBooked,
}: {
  pacienteId: number;
  medicos: Medico[];
  centroId: number | null;
  onClose: () => void;
  onBooked: () => void;
}) {
  const [step, setStep] = useState<Step>(1);

  // Paso 1 / 1.1
  const [tipo, setTipo] = useState<TipoTurno | null>(null);
  const [tipoEstudio, setTipoEstudio] = useState<TipoEstudio | null>(null);
  const [subStep, setSubStep] = useState(false); // true cuando estamos en 1.1

  // Paso 2
  const [medicoId, setMedicoId] = useState<number | null>(null);
  const [fecha, setFecha] = useState<string>(hoyISO());
  const [slot, setSlot] = useState<SlotDisponible | null>(null);

  // Paso 3
  const [descripcion, setDescripcion] = useState("");

  // Paso 4
  const [metodoPago, setMetodoPago] = useState<MetodoPagoUI | null>(null);

  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const medicosFiltrados = useMemo(
    () => filtrarMedicos(medicos, tipo, tipoEstudio),
    [medicos, tipo, tipoEstudio],
  );

  const medico = useMemo(
    () => medicos.find((m) => m.id === medicoId) ?? null,
    [medicos, medicoId],
  );

  // Slots libres (1 semana centrada en `fecha`).
  const slots = useAsync<SlotDisponible[]>(
    () =>
      medicoId
        ? disponibilidadesApi.slots(medicoId, fecha, sumarDiasISO(fecha, 6))
        : Promise.resolve([]),
    [medicoId, fecha],
  );

  // Disponibilidades del médico (para pintar la grilla completa).
  const disponibilidades = useAsync<Disponibilidad[]>(
    () => (medicoId ? disponibilidadesApi.porMedico(medicoId) : Promise.resolve([])),
    [medicoId],
  );

  const grid = useMemo(
    () => construirGrid(fecha, disponibilidades.data ?? [], slots.data ?? []),
    [fecha, disponibilidades.data, slots.data],
  );

  // Precio a cobrar según la selección (se muestra en la confirmación).
  const precio = useAsync<number | null>(
    () =>
      tipo
        ? tarifasApi.precio(tipo, tipo === "ESTUDIO" ? (tipoEstudio ?? undefined) : undefined)
        : Promise.resolve(null),
    [tipo, tipoEstudio],
  );

  const confirmar = async () => {
    if (!medicoId || !slot || !metodoPago) return;
    setError(null);
    setBusy(true);

    // Para Mercado Pago abrimos la pestaña YA (dentro del click) para que el
    // navegador no la bloquee como popup; le ponemos la URL cuando la tengamos.
    const mpWindow = metodoPago === "MERCADO_PAGO" ? window.open("", "_blank") : null;

    try {
      // El pago ahora es una entidad real (ya no se anota como texto). En la
      // descripción solo dejamos el motivo y, si corresponde, el detalle del estudio.
      const motivo = descripcion.trim();
      const descripcionConEstudio =
        tipo === "ESTUDIO" && tipoEstudio
          ? `Estudio: ${tipoEstudioLabel[tipoEstudio]}${motivo ? `\n${motivo}` : ""}`
          : motivo;

      const turno = await turnosApi.agendar({
        pacienteId,
        medicoId,
        centroMedicoId: centroId,
        fecha: slot.fecha,
        hora: slot.hora,
        tipoTurno: tipo!,
        tipoEstudio: tipo === "ESTUDIO" ? tipoEstudio : null,
        duracionTurno: slot.duracionMinutos,
        descripcion: descripcionConEstudio,
        estadoTurno: "PENDIENTE",
      });

      if (turno.id) {
        // Creamos el pago del turno: el monto lo calcula el backend desde la
        // tarifa vigente y queda PENDIENTE hasta que se acredite.
        const pago = await pagosApi.crearParaTurno(turno.id, metodoBackend(metodoPago));

        if (metodoPago === "MERCADO_PAGO" && pago.id) {
          // Con Mercado Pago el turno se confirma cuando el webhook acredita el pago.
          // Abrimos el checkout en la pestaña nueva y volvemos a la app.
          const { initPoint } = await pagosApi.crearPreferenciaMercadoPago(pago.id);
          if (mpWindow) mpWindow.location.href = initPoint;
          else window.open(initPoint, "_blank", "noopener");
          onBooked();
          return;
        }

        // Efectivo (u otros): el turno queda CONFIRMADO ya, con el pago pendiente.
        // Esto dispara el email de confirmación + el evento en Calendar.
        await turnosApi.confirmar(turno.id);
      }

      onBooked();
    } catch (err) {
      if (mpWindow) mpWindow.close();
      setError(err instanceof ApiError ? err.message : "No se pudo reservar el turno.");
    } finally {
      setBusy(false);
    }
  };

  // Avance / retroceso teniendo en cuenta el sub-paso 1.1.
  const irSiguiente = () => {
    setError(null);
    if (step === 1) {
      if (tipo === "ESTUDIO" && !subStep) {
        setSubStep(true);
        return;
      }
      setStep(2);
      setSubStep(false);
      return;
    }
    const next = step + 1;
    setStep((next <= 4 ? next : 4) as Step);
  };

  const irAtras = () => {
    setError(null);
    if (step === 1 && subStep) {
      setSubStep(false);
      return;
    }
    if (step === 2 && tipo === "ESTUDIO") {
      setStep(1);
      setSubStep(true);
      return;
    }
    if (step > 1) setStep((step - 1) as Step);
  };

  const puedeAvanzar =
    (step === 1 && !subStep && tipo != null) ||
    (step === 1 && subStep && tipoEstudio != null) ||
    (step === 2 && medicoId != null && !!fecha && slot != null) ||
    (step === 3) ||
    (step === 4 && metodoPago != null);

  const titulo =
    step === 1 && !subStep
      ? "Seleccione el tipo de turno"
      : step === 1 && subStep
        ? "Seleccione el tipo de estudio"
        : step === 2
          ? "Seleccione el turno"
          : step === 3
            ? "Confirmación de turno"
            : "Método de pago";

  return (
    <Modal
      title={titulo}
      size="lg"
      onClose={onClose}
      footer={
        <>
          {(step > 1 || subStep) && (
            <button className="btn btn-ghost" onClick={irAtras} disabled={busy}>
              Atrás
            </button>
          )}
          <span className="spacer" />
          {step < 4 ? (
            <button
              className="btn btn-primary"
              disabled={!puedeAvanzar}
              onClick={irSiguiente}
            >
              Siguiente <IconArrowRight size={16} />
            </button>
          ) : (
            <button
              className="btn btn-primary"
              onClick={confirmar}
              disabled={busy || !puedeAvanzar}
            >
              {busy ? "Reservando..." : (<><IconCheck size={16} /> Confirmar turno</>)}
            </button>
          )}
        </>
      }
    >
      <Stepper step={step} />
      {error && <ErrorAlert message={error} />}

      {step === 1 && !subStep && (
        <Step1Tipo
          tipo={tipo}
          onPick={(t) => {
            setTipo(t);
            // si cambia de tipo, reseteamos selecciones posteriores.
            setTipoEstudio(null);
            setMedicoId(null);
            setSlot(null);
          }}
        />
      )}

      {step === 1 && subStep && (
        <Step1Estudio
          tipoEstudio={tipoEstudio}
          onPick={(t) => {
            setTipoEstudio(t);
            setMedicoId(null);
            setSlot(null);
          }}
        />
      )}

      {step === 2 && (
        <Step2Turno
          medicos={medicosFiltrados}
          medicoId={medicoId}
          onPickMedico={(id) => {
            setMedicoId(id);
            setSlot(null);
          }}
          fecha={fecha}
          onPickFecha={(f) => {
            setFecha(f);
            setSlot(null);
          }}
          grid={grid}
          loadingSlots={slots.loading || disponibilidades.loading}
          slot={slot}
          onPickSlot={(g) => {
            if (!medicoId) return;
            setSlot({
              fecha,
              hora: g.hora,
              duracionMinutos: g.duracionMinutos,
            });
          }}
        />
      )}

      {step === 3 && medico && slot && (
        <Step3Confirmacion
          medico={medico}
          slot={slot}
          tipo={tipo}
          tipoEstudio={tipoEstudio}
          precio={precio.data ?? null}
          precioCargando={precio.loading}
          descripcion={descripcion}
          onDescripcion={setDescripcion}
        />
      )}

      {step === 4 && (
        <Step4Pago metodo={metodoPago} onPick={setMetodoPago} />
      )}
    </Modal>
  );
}

// -----------------------------------------------------------------------------
function Stepper({ step }: { step: Step }) {
  const labels = ["Tipo", "Turno", "Confirmación", "Pago"];
  return (
    <div className="mb-5 flex items-center gap-2">
      {labels.map((label, i) => {
        const n = (i + 1) as Step;
        const done = step > n;
        const current = step === n;
        return (
          <div key={label} className="flex flex-1 items-center gap-2">
            <span
              className={`flex h-7 w-7 items-center justify-center rounded-full text-xs font-bold ${
                done
                  ? "bg-success text-white"
                  : current
                    ? "bg-primary text-white"
                    : "bg-muted-bg text-muted-fg"
              }`}
            >
              {done ? <IconCheck size={14} /> : n}
            </span>
            <span
              className={`text-xs font-semibold ${current ? "text-text" : "text-text-muted"}`}
            >
              {label}
            </span>
            {i < labels.length - 1 && <span className="ml-1 flex-1 border-t border-border-soft" />}
          </div>
        );
      })}
    </div>
  );
}

// -----------------------------------------------------------------------------
function PickCard({
  active,
  disabled,
  onClick,
  children,
}: {
  active?: boolean;
  disabled?: boolean;
  onClick?: () => void;
  children: ReactNode;
}) {
  return (
    <button
      type="button"
      disabled={disabled}
      onClick={onClick}
      className={`flex min-h-[110px] flex-1 items-center justify-center rounded-sm border px-5 py-6 text-center text-base font-semibold transition-[border-color,background] duration-150 ${
        disabled
          ? "cursor-not-allowed border-border-soft bg-muted-bg text-muted-fg opacity-70"
          : active
            ? "border-primary bg-primary-light text-primary-dark"
            : "border-border-strong bg-surface text-text hover:border-primary-100 hover:bg-primary-light"
      }`}
    >
      {children}
    </button>
  );
}

function PickButton({
  active,
  disabled,
  onClick,
  children,
}: {
  active?: boolean;
  disabled?: boolean;
  onClick?: () => void;
  children: ReactNode;
}) {
  return (
    <button
      type="button"
      disabled={disabled}
      onClick={onClick}
      className={`rounded-sm border px-4 py-3 text-sm font-semibold transition-[border-color,background] duration-150 ${
        disabled
          ? "cursor-not-allowed border-border-soft bg-muted-bg text-muted-fg"
          : active
            ? "border-primary bg-primary text-white"
            : "border-border-strong bg-surface text-text hover:border-primary-100 hover:bg-primary-light"
      }`}
    >
      {children}
    </button>
  );
}

// -----------------------------------------------------------------------------
// Paso 1 — Tipo de turno (CONSULTA / ESTUDIO)
function Step1Tipo({
  tipo,
  onPick,
}: {
  tipo: TipoTurno | null;
  onPick: (t: TipoTurno) => void;
}) {
  return (
    <>
      <p className="mb-4 text-sm text-text-muted">
        ¿Qué tipo de turno querés reservar?
      </p>
      <div className="flex flex-wrap gap-4">
        <PickCard active={tipo === "ESTUDIO"} onClick={() => onPick("ESTUDIO")}>
          Estudio
        </PickCard>
        <PickCard active={tipo === "CONSULTA"} onClick={() => onPick("CONSULTA")}>
          Consulta
        </PickCard>
      </div>
    </>
  );
}

// Paso 1.1 — Tipo de estudio (sólo si tipo === ESTUDIO)
function Step1Estudio({
  tipoEstudio,
  onPick,
}: {
  tipoEstudio: TipoEstudio | null;
  onPick: (t: TipoEstudio) => void;
}) {
  return (
    <>
      <p className="mb-4 text-sm text-text-muted">
        Elegí qué estudio necesitás realizarte.
      </p>
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
        {TIPOS_ESTUDIO.map((t) => (
          <PickButton
            key={t}
            active={tipoEstudio === t}
            onClick={() => onPick(t)}
          >
            {tipoEstudioLabel[t]}
          </PickButton>
        ))}
      </div>
    </>
  );
}

// -----------------------------------------------------------------------------
// Paso 2 — Selección de médico + fecha + horario en un único paso.
function Step2Turno({
  medicos,
  medicoId,
  onPickMedico,
  fecha,
  onPickFecha,
  grid,
  loadingSlots,
  slot,
  onPickSlot,
}: {
  medicos: Medico[];
  medicoId: number | null;
  onPickMedico: (id: number) => void;
  fecha: string;
  onPickFecha: (f: string) => void;
  grid: SlotGrid[];
  loadingSlots: boolean;
  slot: SlotDisponible | null;
  onPickSlot: (g: SlotGrid) => void;
}) {
  return (
    <>
      <div className="mb-4 grid gap-3 sm:grid-cols-2">
        <Field label="Seleccione el médico" required>
          {medicos.length === 0 ? (
            <p className="text-sm text-text-muted">
              No hay profesionales disponibles para esta selección.
            </p>
          ) : (
            <select
              className="input"
              value={medicoId ?? ""}
              onChange={(e) => onPickMedico(Number(e.target.value))}
            >
              <option value="" disabled>Elegí un profesional…</option>
              {medicos.map((m) => (
                <option key={m.id} value={m.id}>
                  Dr/a. {m.nombre} {m.apellido} — {m.especializacion}
                </option>
              ))}
            </select>
          )}
        </Field>
        <Field label="Seleccione la fecha" required>
          <input
            className="input"
            type="date"
            min={hoyISO()}
            value={fecha}
            onChange={(e) => onPickFecha(e.target.value)}
          />
        </Field>
      </div>

      {medicoId == null ? (
        <p className="mt-2 flex items-center gap-2 text-sm text-text-muted">
          <IconStethoscope size={16} /> Elegí un profesional para ver sus horarios.
        </p>
      ) : loadingSlots ? (
        <Loading />
      ) : grid.length === 0 ? (
        <EmptyState
          icon={<IconClock size={36} />}
          title="El profesional no atiende en esta fecha"
          hint="Probá con otro día."
        />
      ) : (
        <>
          <p className="mb-2 mt-1 flex items-center gap-2 text-sm text-text-muted">
            <IconCalendar size={14} /> Horarios para {formatFechaLarga(fecha)}.
            Los que están en gris ya están ocupados o el médico no atiende.
          </p>
          <div className="grid grid-cols-3 gap-2 sm:grid-cols-4 md:grid-cols-5">
            {grid.map((g) => {
              const selected =
                slot != null && slot.fecha === fecha && slot.hora === g.hora;
              return (
                <button
                  key={g.hora}
                  type="button"
                  disabled={!g.disponible}
                  onClick={() => onPickSlot(g)}
                  className={`rounded-sm border px-3 py-2 text-sm font-semibold transition-colors ${
                    !g.disponible
                      ? "cursor-not-allowed border-border-soft bg-muted-bg text-muted-fg"
                      : selected
                        ? "border-primary bg-primary text-white"
                        : "border-primary-100 bg-primary-light text-primary-dark hover:border-primary"
                  }`}
                >
                  {formatHora(g.hora)}
                </button>
              );
            })}
          </div>
        </>
      )}
    </>
  );
}

// -----------------------------------------------------------------------------
// Paso 3 — Resumen + motivo opcional.
function Step3Confirmacion({
  medico,
  slot,
  tipo,
  tipoEstudio,
  precio,
  precioCargando,
  descripcion,
  onDescripcion,
}: {
  medico: Medico;
  slot: SlotDisponible;
  tipo: TipoTurno | null;
  tipoEstudio: TipoEstudio | null;
  precio: number | null;
  precioCargando: boolean;
  descripcion: string;
  onDescripcion: (s: string) => void;
}) {
  return (
    <>
      <div className="card !rounded-sm bg-surface-2 p-4">
        <p className="mb-1 text-sm text-text-muted">
          {tipo === "ESTUDIO" && tipoEstudio
            ? `${tipoEstudioLabel[tipoEstudio]} con`
            : `${tipo ? tipoTurnoLabel[tipo] : "Turno"} con`}
        </p>
        <p className="text-base font-semibold text-primary-dark">
          Dr/a. {medico.nombre} {medico.apellido}
          <span className="ml-2 text-sm font-normal text-text-muted">
            · {medico.especializacion}
          </span>
        </p>
        <p className="mt-3 text-base">
          Su turno es el día <strong>{formatFechaLarga(slot.fecha)}</strong>{" "}
          a las <strong>{formatHora(slot.hora)} hs</strong>{" "}
          <Badge className="badge-info ml-1">{slot.duracionMinutos} min</Badge>
        </p>
        <p className="mt-3 border-t border-border-soft pt-3 text-base">
          Precio:{" "}
          <strong className="text-primary-dark">
            {precioCargando
              ? "…"
              : precio != null
                ? `$ ${precio.toLocaleString("es-AR")}`
                : "—"}
          </strong>
        </p>
      </div>

      <div className="mt-4">
        <Field label="Motivo de la consulta (opcional)">
          <TextArea
            placeholder="Ej: control post-operatorio, dolor de pecho…"
            value={descripcion}
            onChange={(e) => onDescripcion(e.target.value)}
          />
        </Field>
      </div>
    </>
  );
}

// -----------------------------------------------------------------------------
// Paso 4 — Método de pago.
function Step4Pago({
  metodo,
  onPick,
}: {
  metodo: MetodoPagoUI | null;
  onPick: (m: MetodoPagoUI) => void;
}) {
  return (
    <>
      <p className="mb-4 text-sm text-text-muted">
        Elegí cómo querés abonar el turno.
      </p>
      <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
        {METODOS_PAGO.map((m) => (
          <PickCard
            key={m.id}
            active={metodo === m.id}
            disabled={m.disabled}
            onClick={() => !m.disabled && onPick(m.id)}
          >
            {m.label}
          </PickCard>
        ))}
      </div>
      {metodo === "EFECTIVO" && (
        <p className="mt-4 text-sm text-text-muted">
          Tu turno queda <strong>confirmado</strong> y el pago{" "}
          <strong>pendiente</strong>: lo abonás en el centro médico, que registra
          el cobro al recibirlo.
        </p>
      )}
    </>
  );
}
