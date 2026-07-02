package com.pulsesync.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.pulsesync.entity.Turno;
import com.pulsesync.enums.EstadoTurno;
import com.pulsesync.enums.TipoNotificacion;
import com.pulsesync.event.NotificacionTurnoPublisher;
import com.pulsesync.repository.TurnoRepository;
import com.pulsesync.service.AutomatizacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link AutomatizacionService}. Cubre el recordatorio por
 * email (un día antes), el marcado de no-show y la liberación de turnos sin
 * confirmar.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AutomatizacionServiceImpl implements AutomatizacionService {

    /** Ventana (en días) dentro de la cual un turno sin confirmar se libera. */
    private static final int DIAS_LIBERACION_NO_CONFIRMADOS = 2;

    /** Estados "activos" de un turno: reservado, esté o no confirmado. */
    private static final Set<EstadoTurno> ESTADOS_ACTIVOS =
            Set.of(EstadoTurno.PENDIENTE, EstadoTurno.CONFIRMADO);

    private final TurnoRepository turnoRepository;
    private final NotificacionTurnoPublisher notificacionPublisher;

    @Override
    public int enviarRecordatorios() {
        // Turnos de mañana: el recordatorio se envía un día antes del turno.
        LocalDate manana = LocalDate.now().plusDays(1);
        List<Turno> turnos = turnoRepository.findByFechaAndEstadoTurnoIn(manana, ESTADOS_ACTIVOS);
        turnos.forEach(turno -> notificacionPublisher.publicar(turno, TipoNotificacion.RECORDATORIO_DIA));
        return turnos.size();
    }

    @Override
    public int marcarAusentes() {
        List<Turno> vencidos = turnoRepository.findByFechaBeforeAndEstadoTurnoIn(
                LocalDate.now(), ESTADOS_ACTIVOS);
        vencidos.forEach(turno -> turno.setEstadoTurno(EstadoTurno.AUSENTE));
        turnoRepository.saveAll(vencidos);
        return vencidos.size();
    }

    @Override
    public int liberarNoConfirmados() {
        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(DIAS_LIBERACION_NO_CONFIRMADOS);
        // Turnos próximos que siguen PENDIENTE (nunca se confirmaron): se cancelan para
        // liberar el cupo. Al pasar a CANCELADO quedan excluidos del índice único de slot,
        // por lo que el horario vuelve a estar disponible.
        List<Turno> noConfirmados = turnoRepository.findByFechaBetweenAndEstadoTurno(
                hoy, limite, EstadoTurno.PENDIENTE);
        noConfirmados.forEach(turno -> {
            turno.setEstadoTurno(EstadoTurno.CANCELADO);
            notificacionPublisher.publicar(turno, TipoNotificacion.CANCELACION);
        });
        return noConfirmados.size();
    }
}
