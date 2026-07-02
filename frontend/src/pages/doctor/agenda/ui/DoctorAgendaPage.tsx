import { useState } from "react";
import { useAuth } from "@/features/auth/session";
import { ApiError } from "@/shared/api";
import {
  Badge,
  EmptyState,
  Loading,
  Select,
  useToast,
} from "@/shared/ui";
import { IconCalendar } from "@/shared/ui/icons";
import { useAsync, formatHora, hoyISO } from "@/shared/lib";
import { pacientesApi, type Paciente } from "@/entities/patient";
import {
  turnosApi,
  ESTADOS_TURNO,
  estadoTurnoBadge,
  estadoTurnoLabel,
  tipoTurnoLabel,
  type EstadoTurno,
  type Turno,
} from "@/entities/appointment";

/**
 * Pantalla "Mi Agenda" del médico.
 *
 * Tabla con los turnos del médico para la fecha seleccionada (por
 * defecto, el día actual). Permite cambiar el estado de cada turno
 * (PENDIENTE, FINALIZADO, AUSENTE, etc.) desde un select, que dispara
 * `PUT /turnos/{id}` y refresca la lista.
 */
export function DoctorAgendaPage() {
  const { user } = useAuth();
  const medicoId = user?.medicoId ?? 0;
  const toast = useToast();
  const [fecha, setFecha] = useState(hoyISO());

  const turnos = useAsync<Turno[]>(
    async () => (await turnosApi.porFechas(fecha, fecha)).filter((t) => t.medicoId === medicoId),
    [medicoId, fecha],
  );
  const pacientes = useAsync<Paciente[]>(() => pacientesApi.listar(), []);

  const pacienteNombre = (id?: number | null) => {
    const p = pacientes.data?.find((x) => x.id === id);
    return p ? `${p.nombre} ${p.apellido}` : "—";
  };

  const cambiarEstado = async (t: Turno, estado: EstadoTurno) => {
    if (!t.id) return;
    try {
      await turnosApi.actualizar(t.id, { ...t, estadoTurno: estado });
      toast.success("Turno actualizado", `Estado: ${estadoTurnoLabel[estado]}.`);
      turnos.reload();
    } catch (err) {
      toast.error("No se pudo actualizar", err instanceof ApiError ? err.message : undefined);
    }
  };

  const agenda = (turnos.data ?? []).slice().sort((a, b) => a.hora.localeCompare(b.hora));

  return (
    <>
      <div className="page-head row-between">
        <div>
          <h2>Mi Agenda</h2>
          <p>Consultá y actualizá el estado de tus turnos por fecha.</p>
        </div>
        <input
          className="input max-w-[200px]"
          type="date"
          value={fecha}
          onChange={(e) => setFecha(e.target.value)}
        />
      </div>

      <div className="card card-pad">
        {turnos.loading ? (
          <Loading />
        ) : agenda.length === 0 ? (
          <EmptyState icon={<IconCalendar size={42} />} title="No hay turnos para esta fecha" />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Hora</th>
                  <th>Paciente</th>
                  <th>Tipo</th>
                  <th>Motivo</th>
                  <th>Estado</th>
                  <th>Cambiar estado</th>
                </tr>
              </thead>
              <tbody>
                {agenda.map((t) => (
                  <tr key={t.id}>
                    <td className="td-strong mono">{formatHora(t.hora)}</td>
                    <td>{pacienteNombre(t.pacienteId)}</td>
                    <td>{tipoTurnoLabel[t.tipoTurno]}</td>
                    <td className="text-muted">{t.descripcion || "—"}</td>
                    <td>
                      <Badge className={estadoTurnoBadge[t.estadoTurno ?? "PENDIENTE"]}>
                        {estadoTurnoLabel[t.estadoTurno ?? "PENDIENTE"]}
                      </Badge>
                    </td>
                    <td className="max-w-[170px]">
                      <Select
                        value={t.estadoTurno ?? "PENDIENTE"}
                        onChange={(e) => cambiarEstado(t, e.target.value as EstadoTurno)}
                      >
                        {ESTADOS_TURNO.map((s) => (
                          <option key={s} value={s}>{estadoTurnoLabel[s]}</option>
                        ))}
                      </Select>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  );
}
