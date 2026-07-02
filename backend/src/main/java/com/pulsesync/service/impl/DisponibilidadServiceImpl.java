package com.pulsesync.service.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.pulsesync.dto.DisponibilidadDTO;
import com.pulsesync.dto.SlotDisponibleDTO;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.DisponibilidadMapper;
import com.pulsesync.enums.DiaSemana;
import com.pulsesync.enums.EstadoTurno;
import com.pulsesync.entity.Disponibilidad;
import com.pulsesync.entity.Medico;
import com.pulsesync.repository.DisponibilidadRepository;
import com.pulsesync.repository.MedicoRepository;
import com.pulsesync.repository.TurnoRepository;
import com.pulsesync.service.DisponibilidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link DisponibilidadService}. Además del ABM, se ocupa
 * de expandir las franjas semanales del médico en cupos concretos (slots) y
 * de descartar los que ya están ocupados o pertenecen al pasado, devolviendo
 * los huecos reales que el paciente puede reservar.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DisponibilidadServiceImpl implements DisponibilidadService {

    private final DisponibilidadRepository disponibilidadRepository;
    private final MedicoRepository medicoRepository;
    private final TurnoRepository turnoRepository;
    private final DisponibilidadMapper disponibilidadMapper;

    @Override
    public DisponibilidadDTO crearParaMedico(Long medicoId, DisponibilidadDTO dto) {
        Medico medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Medico con id " + medicoId));
        Disponibilidad disponibilidad = disponibilidadMapper.toEntity(dto);
        // Al agregarla a la colección del médico (cascade ALL) se persiste y se asigna la FK medico_id
        medico.getDisponibilidades().add(disponibilidad);
        medicoRepository.save(medico);
        return disponibilidadMapper.toDTO(disponibilidad);
    }

    @Override
    public DisponibilidadDTO actualizar(Long id, DisponibilidadDTO dto) {
        Disponibilidad disponibilidad = buscarEntidad(id);
        disponibilidadMapper.copiarDatos(disponibilidad, dto);
        return disponibilidadMapper.toDTO(disponibilidadRepository.save(disponibilidad));
    }

    @Override
    @Transactional(readOnly = true)
    public DisponibilidadDTO buscarPorId(Long id) {
        return disponibilidadMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DisponibilidadDTO> listarPorMedico(Long medicoId) {
        Medico medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Medico con id " + medicoId));
        return medico.getDisponibilidades().stream()
                .map(disponibilidadMapper::toDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!disponibilidadRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe una Disponibilidad con id " + id);
        }
        disponibilidadRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean medicoAtiendeElDia(Long medicoId, DiaSemana diaSemana) {
        return disponibilidadRepository.existeDisponibilidadActiva(medicoId, diaSemana);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SlotDisponibleDTO> obtenerSlotsDisponibles(Long medicoId, LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Debe indicar las fechas 'desde' y 'hasta'");
        }
        if (hasta.isBefore(desde)) {
            throw new IllegalArgumentException("La fecha 'hasta' no puede ser anterior a 'desde'");
        }

        Medico medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Medico con id " + medicoId));

        // Cupos ya tomados (no cancelados) del médico en el rango: clave (fecha + hora).
        Set<LocalDateTime> ocupados = turnoRepository
                .findByMedicoIdAndFechaBetween(medicoId, desde, hasta).stream()
                .filter(t -> t.getEstadoTurno() != EstadoTurno.CANCELADO)
                .filter(t -> t.getFecha() != null && t.getHora() != null)
                .map(t -> LocalDateTime.of(t.getFecha(), t.getHora()))
                .collect(Collectors.toSet());

        LocalDateTime ahora = LocalDateTime.now();
        List<SlotDisponibleDTO> slots = new ArrayList<>();

        for (LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1)) {
            DiaSemana diaSemana = toDiaSemana(dia.getDayOfWeek());
            if (diaSemana == null) {
                continue; // el modelo solo contempla días hábiles
            }
            final LocalDate fechaDia = dia;
            medico.getDisponibilidades().stream()
                    .filter(d -> Boolean.TRUE.equals(d.getActivo()))
                    .filter(d -> d.getDiaSemana() == diaSemana)
                    .forEach(d -> agregarSlotsDeFranja(d, fechaDia, ahora, ocupados, slots));
        }

        slots.sort(Comparator.comparing(SlotDisponibleDTO::getFecha)
                .thenComparing(SlotDisponibleDTO::getHora));
        return slots;
    }

    /**
     * Expande una franja de disponibilidad en slots de su duración y agrega a la
     * lista solo los que están a futuro y no ocupados. Un slot se incluye únicamente
     * si entra completo dentro de la franja (su fin no supera la horaFin).
     */
    private void agregarSlotsDeFranja(Disponibilidad d, LocalDate fechaDia, LocalDateTime ahora,
                                      Set<LocalDateTime> ocupados, List<SlotDisponibleDTO> slots) {
        Integer duracion = d.getDuracionTurno();
        if (duracion == null || duracion <= 0 || d.getHoraInicio() == null || d.getHoraFin() == null) {
            return;
        }
        for (LocalTime hora = d.getHoraInicio();
             !hora.plusMinutes(duracion).isAfter(d.getHoraFin());
             hora = hora.plusMinutes(duracion)) {
            LocalDateTime inicioSlot = LocalDateTime.of(fechaDia, hora);
            if (inicioSlot.isAfter(ahora) && !ocupados.contains(inicioSlot)) {
                slots.add(new SlotDisponibleDTO(fechaDia, hora, duracion));
            }
        }
    }

    private DiaSemana toDiaSemana(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> DiaSemana.LUNES;
            case TUESDAY -> DiaSemana.MARTES;
            case WEDNESDAY -> DiaSemana.MIERCOLES;
            case THURSDAY -> DiaSemana.JUEVES;
            case FRIDAY -> DiaSemana.VIERNES;
            case SATURDAY, SUNDAY -> null;
        };
    }

    private Disponibilidad buscarEntidad(Long id) {
        return disponibilidadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una Disponibilidad con id " + id));
    }
}
