package com.pulsesync.service.impl;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.pulsesync.dto.PicoHorarioDTO;
import com.pulsesync.dto.ProfesionalDemandadoDTO;
import com.pulsesync.dto.TurnoDTO;
import com.pulsesync.dto.TurnosPorDiaDTO;
import com.pulsesync.dto.TurnosPorEspecialidadDTO;
import com.pulsesync.exception.HorarioNoDisponibleException;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.exception.TurnoCanceladoFueraDePlazoException;
import com.pulsesync.mapper.TurnoMapper;
import com.pulsesync.enums.DiaSemana;
import com.pulsesync.enums.EstadoTurno;
import com.pulsesync.entity.Medico;
import com.pulsesync.entity.Pago;
import com.pulsesync.entity.Turno;
import com.pulsesync.enums.TipoNotificacion;
import com.pulsesync.event.NotificacionTurnoPublisher;
import com.pulsesync.event.TurnoBroadcaster;
import com.pulsesync.repository.CentroMedicoRepository;
import com.pulsesync.repository.DisponibilidadRepository;
import com.pulsesync.repository.MedicoRepository;
import com.pulsesync.repository.PacienteRepository;
import com.pulsesync.repository.PagoRepository;
import com.pulsesync.repository.TurnoRepository;
import com.pulsesync.service.TurnoService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link TurnoService}. Núcleo de la lógica de agenda:
 * <ul>
 *   <li>Valida disponibilidad y solapamiento al agendar (regla CP-01).</li>
 *   <li>Sólo permite cancelar con al menos 72 horas de anticipación.</li>
 *   <li>Captura {@link DataIntegrityViolationException} para traducir la
 *       violación del índice único parcial a un error de negocio claro.</li>
 *   <li>Provee las consultas agregadas que alimentan el dashboard
 *       administrativo (ausentismo, ingresos, ranking, picos horarios).</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Transactional
public class TurnoServiceImpl implements TurnoService {

    /** Anticipación mínima (en horas) requerida para poder cancelar un turno. */
    private static final long HORAS_MINIMAS_CANCELACION = 72;

    private final TurnoRepository turnoRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final CentroMedicoRepository centroMedicoRepository;
    private final PagoRepository pagoRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final TurnoMapper turnoMapper;
    private final NotificacionTurnoPublisher notificacionPublisher;
    private final TurnoBroadcaster turnoBroadcaster;

    @Override
    public TurnoDTO crear(TurnoDTO dto) {
        Turno turno = turnoMapper.toEntity(dto);
        asignarRelaciones(turno, dto);
        return turnoMapper.toDTO(turnoRepository.save(turno));
    }

    @Override
    public TurnoDTO actualizar(Long id, TurnoDTO dto) {
        Turno turno = buscarEntidad(id);
        turnoMapper.copiarDatos(turno, dto);
        asignarRelaciones(turno, dto);
        return turnoMapper.toDTO(turnoRepository.save(turno));
    }

    @Override
    @Transactional(readOnly = true)
    public TurnoDTO buscarPorId(Long id) {
        return turnoMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoDTO> listar() {
        return turnoRepository.findAll().stream()
                .map(turnoMapper::toDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!turnoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe un Turno con id " + id);
        }
        turnoRepository.deleteById(id);
    }

    /**
     * Agenda un turno validando que el médico tenga disponibilidad activa el día de la semana
     * correspondiente a la fecha. Si no se indica el estado, queda PENDIENTE.
     */
    @Override
    public TurnoDTO agendar(TurnoDTO dto) {
        if (dto.getMedicoId() == null) {
            throw new IllegalArgumentException("El turno debe tener un médico asignado");
        }
        if (dto.getFecha() == null) {
            throw new IllegalArgumentException("El turno debe tener una fecha");
        }
        if (dto.getHora() == null) {
            throw new IllegalArgumentException("El turno debe tener una hora");
        }

        DiaSemana dia = toDiaSemana(dto.getFecha().getDayOfWeek());
        if (dia == null) {
            throw new IllegalStateException("El médico no atiende los fines de semana");
        }
        if (!disponibilidadRepository.existeDisponibilidadActiva(dto.getMedicoId(), dia)) {
            throw new IllegalStateException("El médico no tiene disponibilidad activa el día " + dia);
        }

        // Regla de NO SOLAPAMIENTO: un médico no puede tener dos turnos ACTIVOS en el mismo
        // (fecha, hora). Los turnos CANCELADO se excluyen, por eso al cancelar el horario
        // vuelve a quedar libre. Este chequeo da un error claro en el caso normal; la
        // garantía real bajo concurrencia (CP-01) la aporta el índice único parcial de la BD
        // (ver db/indice_unico_turno_slot.sql), respaldado por el catch de más abajo.
        if (turnoRepository.existsByMedicoIdAndFechaAndHoraAndEstadoTurnoNot(
                dto.getMedicoId(), dto.getFecha(), dto.getHora(), EstadoTurno.CANCELADO)) {
            throw new HorarioNoDisponibleException(
                    "El horario " + dto.getFecha() + " " + dto.getHora()
                            + " ya está ocupado para el médico seleccionado.");
        }

        Turno turno = turnoMapper.toEntity(dto);
        if (turno.getEstadoTurno() == null) {
            turno.setEstadoTurno(EstadoTurno.PENDIENTE);
        }
        asignarRelaciones(turno, dto);

        try {
            // saveAndFlush fuerza el INSERT dentro de este try/catch: si dos transacciones
            // concurrentes pasaron el chequeo anterior, el índice único parcial hará fallar a
            // todas menos una con DataIntegrityViolationException, que traducimos a un 409 claro.
            // El turno nace PENDIENTE: todavía no se notifica ni se agenda en Calendar.
            // Eso ocurre al CONFIRMAR (ver confirmar()), cuando se recibió el pago o el
            // paciente confirmó su asistencia.
            Turno guardado = turnoRepository.saveAndFlush(turno);
            turnoBroadcaster.turnosCambiaron();
            return turnoMapper.toDTO(guardado);
        } catch (DataIntegrityViolationException ex) {
            throw new HorarioNoDisponibleException(
                    "El horario " + dto.getFecha() + " " + dto.getHora()
                            + " acaba de ser reservado por otra persona. Por favor, elegí otro horario.");
        }
    }

    /**
     * Confirma un turno PENDIENTE (por ejemplo, cuando el administrador recibe el pago en
     * efectivo o el paciente confirma su asistencia). Solo entonces se notifica la
     * confirmación al paciente y se agenda el evento en Google Calendar. Un turno que no
     * esté PENDIENTE no se puede confirmar.
     */
    @Override
    public TurnoDTO confirmar(Long turnoId) {
        Turno turno = buscarEntidad(turnoId);

        if (turno.getEstadoTurno() != EstadoTurno.PENDIENTE) {
            throw new IllegalStateException(
                    "Solo se puede confirmar un turno en estado PENDIENTE; estado actual: "
                            + turno.getEstadoTurno());
        }

        turno.setEstadoTurno(EstadoTurno.CONFIRMADO);
        // El publisher persiste el cambio de estado + la notificación y emite el evento
        // (que dispara el email de confirmación y la creación del evento en Calendar).
        notificacionPublisher.publicar(turno, TipoNotificacion.CONFIRMACION_TURNO);
        turnoBroadcaster.turnosCambiaron();
        return turnoMapper.toDTO(turno);
    }

    /**
     * Cancela un turno aplicando la regla de negocio de las 72 horas: solo se permite cancelar
     * con al menos 72 hs de anticipación respecto del inicio del turno. La validación vive
     * SIEMPRE en el backend; el frontend nunca decide si un turno se puede cancelar.
     */
    @Override
    public TurnoDTO cancelar(Long turnoId) {
        Turno turno = buscarEntidad(turnoId);

        if (turno.getEstadoTurno() == EstadoTurno.CANCELADO) {
            throw new IllegalStateException("El turno ya se encuentra cancelado");
        }
        if (turno.getEstadoTurno() == EstadoTurno.FINALIZADO
                || turno.getEstadoTurno() == EstadoTurno.AUSENTE) {
            throw new IllegalStateException(
                    "No se puede cancelar un turno en estado " + turno.getEstadoTurno());
        }
        if (turno.getFecha() == null || turno.getHora() == null) {
            throw new IllegalStateException("El turno no tiene fecha y hora válidas para evaluar el plazo");
        }

        LocalDateTime inicioTurno = LocalDateTime.of(turno.getFecha(), turno.getHora());
        long horasDeAnticipacion = Duration.between(LocalDateTime.now(), inicioTurno).toHours();
        if (horasDeAnticipacion < HORAS_MINIMAS_CANCELACION) {
            throw new TurnoCanceladoFueraDePlazoException(
                    "La cancelación requiere al menos " + HORAS_MINIMAS_CANCELACION
                            + " horas de anticipación respecto del inicio del turno.");
        }

        turno.setEstadoTurno(EstadoTurno.CANCELADO);
        // El publisher persiste el cambio de estado + la notificación y emite el evento.
        notificacionPublisher.publicar(turno, TipoNotificacion.CANCELACION);
        turnoBroadcaster.turnosCambiaron();
        return turnoMapper.toDTO(turno);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoDTO> buscarPorRangoDeFechas(LocalDate desde, LocalDate hasta) {
        return turnoRepository.findByFechaBetween(desde, hasta).stream()
                .map(turnoMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoDTO> listarPorPaciente(Long pacienteId) {
        return turnoRepository.findByPacienteId(pacienteId).stream()
                .map(turnoMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoDTO> obtenerTurnosParaRecordatorio72hs() {
        LocalDate dentroDe3Dias = LocalDate.now().plusDays(3);
        return turnoRepository.findByFechaAndEstadoTurno(dentroDe3Dias, EstadoTurno.PENDIENTE).stream()
                .map(turnoMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoDTO> obtenerTurnosDelDia() {
        return turnoRepository.findByFecha(LocalDate.now()).stream()
                .map(turnoMapper::toDTO)
                .toList();
    }

    @Override
    public TurnoDTO vincularPago(Long turnoId, Long pagoId) {
        Turno turno = buscarEntidad(turnoId);
        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Pago con id " + pagoId));
        turno.setPago(pago);
        return turnoMapper.toDTO(turnoRepository.save(turno));
    }

    @Override
    @Transactional(readOnly = true)
    public Double calcularTasaAusentismo(LocalDate desde, LocalDate hasta) {
        Double tasa = turnoRepository.calcularTasaAusentismo(desde, hasta);
        return tasa != null ? tasa : 0.0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfesionalDemandadoDTO> obtenerProfesionalesMasDemandados(int top) {
        return turnoRepository.findProfesionalesMasDemandados(PageRequest.of(0, top)).stream()
                .map(fila -> {
                    Medico medico = (Medico) fila[0];
                    Long cantidad = (Long) fila[1];
                    return new ProfesionalDemandadoDTO(
                            medico.getId(),
                            medico.getNombre(),
                            medico.getApellido(),
                            medico.getEspecializacion(),
                            cantidad
                    );
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnosPorDiaDTO> obtenerTurnosPorDia(LocalDate desde, LocalDate hasta) {
        return turnoRepository.contarTurnosPorDia(desde, hasta).stream()
                .map(fila -> new TurnosPorDiaDTO(
                        (LocalDate) fila[0],
                        ((Number) fila[1]).longValue()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnosPorEspecialidadDTO> obtenerTurnosPorEspecialidad(LocalDate desde, LocalDate hasta) {
        return turnoRepository.contarTurnosPorEspecialidad(desde, hasta).stream()
                .map(fila -> new TurnosPorEspecialidadDTO(
                        (String) fila[0],
                        ((Number) fila[1]).longValue()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularIngresos(LocalDate desde, LocalDate hasta) {
        BigDecimal ingresos = turnoRepository.calcularIngresos(desde, hasta);
        return ingresos != null ? ingresos : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PicoHorarioDTO> obtenerPicosHorarios(LocalDate desde, LocalDate hasta) {
        return turnoRepository.contarPicosHorarios(desde, hasta).stream()
                .map(fila -> new PicoHorarioDTO(
                        ((Number) fila[0]).intValue(),
                        ((Number) fila[1]).longValue()))
                .toList();
    }

    // ---------- Helpers ----------

    private void asignarRelaciones(Turno turno, TurnoDTO dto) {
        if (dto.getPacienteId() != null) {
            turno.setPaciente(pacienteRepository.findById(dto.getPacienteId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe un Paciente con id " + dto.getPacienteId())));
        }
        if (dto.getMedicoId() != null) {
            turno.setMedico(medicoRepository.findById(dto.getMedicoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe un Medico con id " + dto.getMedicoId())));
        }
        if (dto.getCentroMedicoId() != null) {
            turno.setCentroMedico(centroMedicoRepository.findById(dto.getCentroMedicoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe un CentroMedico con id " + dto.getCentroMedicoId())));
        }
        if (dto.getPagoId() != null) {
            turno.setPago(pagoRepository.findById(dto.getPagoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe un Pago con id " + dto.getPagoId())));
        }
    }

    private DiaSemana toDiaSemana(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> DiaSemana.LUNES;
            case TUESDAY -> DiaSemana.MARTES;
            case WEDNESDAY -> DiaSemana.MIERCOLES;
            case THURSDAY -> DiaSemana.JUEVES;
            case FRIDAY -> DiaSemana.VIERNES;
            case SATURDAY, SUNDAY -> null; // el modelo solo contempla días hábiles
        };
    }

    private Turno buscarEntidad(Long id) {
        return turnoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Turno con id " + id));
    }
}
