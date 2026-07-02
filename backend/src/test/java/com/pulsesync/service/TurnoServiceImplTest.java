package com.pulsesync.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Optional;

import com.pulsesync.dto.TurnoDTO;
import com.pulsesync.entity.Turno;
import com.pulsesync.enums.DiaSemana;
import com.pulsesync.enums.EstadoTurno;
import com.pulsesync.enums.TipoNotificacion;
import com.pulsesync.enums.TipoTurno;
import com.pulsesync.event.NotificacionTurnoPublisher;
import com.pulsesync.exception.HorarioNoDisponibleException;
import com.pulsesync.exception.TurnoCanceladoFueraDePlazoException;
import com.pulsesync.mapper.TurnoMapper;
import com.pulsesync.repository.*;
import com.pulsesync.service.impl.TurnoServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitarios de las reglas de negocio de turnos (sin base de datos).
 * Cubren la regla de cancelación de 72 hs (CP-02), el rechazo de solapamiento
 * (CP-01) y la confirmación de turnos (transición PENDIENTE → CONFIRMADO).
 */
@ExtendWith(MockitoExtension.class)
class TurnoServiceImplTest {

    @Mock private TurnoRepository turnoRepository;
    @Mock private PacienteRepository pacienteRepository;
    @Mock private MedicoRepository medicoRepository;
    @Mock private CentroMedicoRepository centroMedicoRepository;
    @Mock private PagoRepository pagoRepository;
    @Mock private DisponibilidadRepository disponibilidadRepository;
    @Mock private TurnoMapper turnoMapper;
    @Mock private NotificacionTurnoPublisher notificacionPublisher;

    @InjectMocks private TurnoServiceImpl turnoService;

    // ---------- Cancelación (regla de las 72 hs) ----------

    @Test
    @DisplayName("RN-02: cancelar con menos de 72 hs de anticipación lanza excepción y no notifica")
    void cancelar_conMenosDe72hs_lanzaExcepcion() {
        LocalDateTime en48hs = LocalDateTime.now().plusHours(48);
        Turno turno = turnoPendienteEn(en48hs);
        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));

        assertThatThrownBy(() -> turnoService.cancelar(1L))
                .isInstanceOf(TurnoCanceladoFueraDePlazoException.class);

        assertThat(turno.getEstadoTurno()).isEqualTo(EstadoTurno.PENDIENTE);
        verify(notificacionPublisher, never()).publicar(any(), any());
    }

    @Test
    @DisplayName("RN-02: cancelar con más de 72 hs deja el turno CANCELADO y publica la cancelación")
    void cancelar_conMasDe72hs_marcaCanceladoYNotifica() {
        LocalDateTime en5dias = LocalDateTime.now().plusDays(5);
        Turno turno = turnoPendienteEn(en5dias);
        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
        when(turnoMapper.toDTO(turno)).thenReturn(new TurnoDTO());

        turnoService.cancelar(1L);

        assertThat(turno.getEstadoTurno()).isEqualTo(EstadoTurno.CANCELADO);
        verify(notificacionPublisher).publicar(turno, TipoNotificacion.CANCELACION);
    }

    // ---------- Agendar (no solapamiento) ----------

    @Test
    @DisplayName("RN-04: agendar sobre un horario ya ocupado lanza HorarioNoDisponibleException")
    void agendar_horarioOcupado_lanzaConflicto() {
        LocalDate lunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        LocalTime hora = LocalTime.of(10, 0);

        TurnoDTO dto = new TurnoDTO();
        dto.setMedicoId(7L);
        dto.setFecha(lunes);
        dto.setHora(hora);
        dto.setTipoTurno(TipoTurno.CONSULTA);

        when(disponibilidadRepository.existeDisponibilidadActiva(7L, DiaSemana.LUNES)).thenReturn(true);
        when(turnoRepository.existsByMedicoIdAndFechaAndHoraAndEstadoTurnoNot(
                7L, lunes, hora, EstadoTurno.CANCELADO)).thenReturn(true);

        assertThatThrownBy(() -> turnoService.agendar(dto))
                .isInstanceOf(HorarioNoDisponibleException.class);

        verify(turnoRepository, never()).saveAndFlush(any());
    }

    // ---------- Confirmación (PENDIENTE → CONFIRMADO) ----------

    @Test
    @DisplayName("Confirmar un turno PENDIENTE lo pasa a CONFIRMADO y publica la confirmación")
    void confirmar_turnoPendiente_pasaAConfirmadoYNotifica() {
        Turno turno = new Turno();
        turno.setEstadoTurno(EstadoTurno.PENDIENTE);
        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));
        when(turnoMapper.toDTO(turno)).thenReturn(new TurnoDTO());

        turnoService.confirmar(1L);

        assertThat(turno.getEstadoTurno()).isEqualTo(EstadoTurno.CONFIRMADO);
        verify(notificacionPublisher).publicar(turno, TipoNotificacion.CONFIRMACION_TURNO);
    }

    @Test
    @DisplayName("Confirmar un turno que no está PENDIENTE lanza excepción y no notifica")
    void confirmar_turnoNoPendiente_lanzaExcepcionYNoNotifica() {
        Turno turno = new Turno();
        turno.setEstadoTurno(EstadoTurno.CONFIRMADO);
        when(turnoRepository.findById(1L)).thenReturn(Optional.of(turno));

        assertThatThrownBy(() -> turnoService.confirmar(1L))
                .isInstanceOf(IllegalStateException.class);

        verify(notificacionPublisher, never()).publicar(any(), any());
    }

    // ---------- Helpers ----------

    private Turno turnoPendienteEn(LocalDateTime momento) {
        Turno turno = new Turno();
        turno.setEstadoTurno(EstadoTurno.PENDIENTE);
        turno.setFecha(momento.toLocalDate());
        turno.setHora(momento.toLocalTime());
        return turno;
    }
}
