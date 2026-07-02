import { useState } from "react";
import { useAuth } from "@/features/auth/session";
import { ApiError } from "@/shared/api";
import {
  Badge,
  ConfirmDialog,
  EmptyState,
  Loading,
  useToast,
} from "@/shared/ui";
import { IconCalendar, IconPlus } from "@/shared/ui/icons";
import { useAsync, esFuturo, formatFecha, formatHora } from "@/shared/lib";
import {
  turnosApi,
  estadoTurnoBadge,
  estadoTurnoLabel,
  tipoTurnoLabel,
  type Turno,
} from "@/entities/appointment";
import { medicosApi, type Medico } from "@/entities/doctor";
import { centrosApi, type CentroMedico } from "@/entities/medical-center";
import { BookingWizardPage } from "@/pages/patient/booking";

/**
 * Pantalla "Mis Turnos" del paciente.
 *
 * Lista en orden cronológico inverso todos los turnos del paciente
 * (pasados y futuros) con su estado y permite:
 *  - Reservar un turno nuevo abriendo el `BookingWizardPage`.
 *  - Cancelar un turno futuro pendiente; la regla de 72hs la valida el
 *    backend (que responde con un mensaje legible si no aplica).
 */
export function PatientAppointmentsPage() {
  const { user } = useAuth();
  const pacienteId = user?.pacienteId ?? 0;
  const toast = useToast();

  const turnos = useAsync<Turno[]>(() => turnosApi.porPaciente(pacienteId), [pacienteId]);
  const medicos = useAsync<Medico[]>(() => medicosApi.listar(), []);
  const centros = useAsync<CentroMedico[]>(() => centrosApi.listar().catch(() => []), []);

  const [showBooking, setShowBooking] = useState(false);
  const [toCancel, setToCancel] = useState<Turno | null>(null);
  const [cancelBusy, setCancelBusy] = useState(false);

  const medicoNombre = (id?: number | null) => {
    const m = medicos.data?.find((x) => x.id === id);
    return m ? `Dr/a. ${m.nombre} ${m.apellido}` : "—";
  };

  const ordenados = (turnos.data ?? [])
    .slice()
    .sort((a, b) => (b.fecha + b.hora).localeCompare(a.fecha + a.hora));

  const cancelar = async () => {
    if (!toCancel?.id) return;
    setCancelBusy(true);
    try {
      await turnosApi.cancelar(toCancel.id);
      toast.success("Turno cancelado", "Tu turno fue cancelado correctamente.");
      setToCancel(null);
      turnos.reload();
    } catch (err) {
      toast.error("No se pudo cancelar", err instanceof ApiError ? err.message : undefined);
    } finally {
      setCancelBusy(false);
    }
  };

  return (
    <>
      <div className="page-head row-between">
        <div>
          <h2>Mis Turnos</h2>
          <p>Gestioná tus turnos: reservá nuevos o cancelá los que ya no necesités.</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowBooking(true)}>
          <IconPlus size={18} /> Nuevo turno
        </button>
      </div>

      <div className="card card-pad">
        {turnos.loading ? (
          <Loading />
        ) : ordenados.length === 0 ? (
          <EmptyState icon={<IconCalendar size={42} />} title="No tenés turnos registrados" hint="Reservá tu primer turno con el botón 'Nuevo turno'." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Fecha</th>
                  <th>Hora</th>
                  <th>Tipo</th>
                  <th>Profesional</th>
                  <th>Motivo</th>
                  <th>Estado</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {ordenados.map((t) => {
                  const cancelable = t.estadoTurno === "PENDIENTE" && esFuturo(t.fecha, t.hora);
                  return (
                    <tr key={t.id}>
                      <td className="td-strong">{formatFecha(t.fecha)}</td>
                      <td className="mono">{formatHora(t.hora)}</td>
                      <td>{tipoTurnoLabel[t.tipoTurno]}</td>
                      <td>{medicoNombre(t.medicoId)}</td>
                      <td className="text-muted">{t.descripcion || "—"}</td>
                      <td>
                        <Badge className={estadoTurnoBadge[t.estadoTurno ?? "PENDIENTE"]}>
                          {estadoTurnoLabel[t.estadoTurno ?? "PENDIENTE"]}
                        </Badge>
                      </td>
                      <td className="table-actions">
                        {cancelable && (
                          <button className="btn btn-danger-ghost btn-sm" onClick={() => setToCancel(t)}>
                            Cancelar
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {showBooking && (
        <BookingWizardPage
          pacienteId={pacienteId}
          medicos={medicos.data ?? []}
          centroId={centros.data?.[0]?.id ?? null}
          onClose={() => setShowBooking(false)}
          onBooked={() => {
            setShowBooking(false);
            turnos.reload();
            toast.success("Turno reservado", "Tu turno quedó registrado como pendiente.");
          }}
        />
      )}

      {toCancel && (
        <ConfirmDialog
          title="Cancelar turno"
          message={`¿Seguro que querés cancelar el turno del ${formatFecha(toCancel.fecha)} a las ${formatHora(toCancel.hora)}?`}
          confirmLabel="Sí, cancelar"
          danger
          busy={cancelBusy}
          onConfirm={cancelar}
          onCancel={() => setToCancel(null)}
        />
      )}
    </>
  );
}
