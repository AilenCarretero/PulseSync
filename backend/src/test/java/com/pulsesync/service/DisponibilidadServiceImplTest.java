package com.pulsesync.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

import com.pulsesync.dto.SlotDisponibleDTO;
import com.pulsesync.entity.Disponibilidad;
import com.pulsesync.entity.Medico;
import com.pulsesync.entity.Turno;
import com.pulsesync.enums.DiaSemana;
import com.pulsesync.enums.EstadoTurno;
import com.pulsesync.mapper.DisponibilidadMapper;
import com.pulsesync.repository.DisponibilidadRepository;
import com.pulsesync.repository.MedicoRepository;
import com.pulsesync.repository.TurnoRepository;
import com.pulsesync.service.impl.DisponibilidadServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitarios del cálculo de horarios libres (slots) de un médico.
 * Verifican que la franja se expande en slots de su duración y que se descartan
 * los cupos ya ocupados por turnos no cancelados.
 */
@ExtendWith(MockitoExtension.class)
class DisponibilidadServiceImplTest {

    @Mock private DisponibilidadRepository disponibilidadRepository;
    @Mock private MedicoRepository medicoRepository;
    @Mock private TurnoRepository turnoRepository;
    @Mock private DisponibilidadMapper disponibilidadMapper;

    @InjectMocks private DisponibilidadServiceImpl disponibilidadService;

    private static final Long MEDICO_ID = 3L;

    @Test
    @DisplayName("Franja 08:00–09:00 cada 30' sin turnos => 2 slots (08:00 y 08:30)")
    void obtenerSlots_sinOcupados_devuelveTodosLosHuecos() {
        LocalDate lunes = proximoLunesFuturo();
        Medico medico = medicoConFranja(DiaSemana.LUNES, LocalTime.of(8, 0), LocalTime.of(9, 0), 30);

        when(medicoRepository.findById(MEDICO_ID)).thenReturn(Optional.of(medico));
        when(turnoRepository.findByMedicoIdAndFechaBetween(eq(MEDICO_ID), eq(lunes), eq(lunes)))
                .thenReturn(List.of());

        List<SlotDisponibleDTO> slots = disponibilidadService.obtenerSlotsDisponibles(MEDICO_ID, lunes, lunes);

        assertThat(slots).extracting(SlotDisponibleDTO::getHora)
                .containsExactly(LocalTime.of(8, 0), LocalTime.of(8, 30));
    }

    @Test
    @DisplayName("Un turno PENDIENTE a las 08:00 excluye ese slot")
    void obtenerSlots_conUnTurnoOcupado_loExcluye() {
        LocalDate lunes = proximoLunesFuturo();
        Medico medico = medicoConFranja(DiaSemana.LUNES, LocalTime.of(8, 0), LocalTime.of(9, 0), 30);

        Turno ocupado = new Turno();
        ocupado.setFecha(lunes);
        ocupado.setHora(LocalTime.of(8, 0));
        ocupado.setEstadoTurno(EstadoTurno.PENDIENTE);

        when(medicoRepository.findById(MEDICO_ID)).thenReturn(Optional.of(medico));
        when(turnoRepository.findByMedicoIdAndFechaBetween(eq(MEDICO_ID), eq(lunes), eq(lunes)))
                .thenReturn(List.of(ocupado));

        List<SlotDisponibleDTO> slots = disponibilidadService.obtenerSlotsDisponibles(MEDICO_ID, lunes, lunes);

        assertThat(slots).extracting(SlotDisponibleDTO::getHora)
                .containsExactly(LocalTime.of(8, 30));
    }

    /** Un lunes con margen futuro suficiente para que los slots no queden "en el pasado". */
    private LocalDate proximoLunesFuturo() {
        return LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY)).plusWeeks(1);
    }

    private Medico medicoConFranja(DiaSemana dia, LocalTime inicio, LocalTime fin, int duracion) {
        Disponibilidad disponibilidad = new Disponibilidad();
        disponibilidad.setDiaSemana(dia);
        disponibilidad.setHoraInicio(inicio);
        disponibilidad.setHoraFin(fin);
        disponibilidad.setDuracionTurno(duracion);
        disponibilidad.setActivo(true);

        Medico medico = new Medico();
        medico.getDisponibilidades().add(disponibilidad);
        return medico;
    }
}
