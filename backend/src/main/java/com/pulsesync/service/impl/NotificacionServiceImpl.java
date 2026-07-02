package com.pulsesync.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.pulsesync.dto.NotificacionDTO;
import com.pulsesync.enums.EstadoNotificacion;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.NotificacionMapper;
import com.pulsesync.entity.Notificacion;
import com.pulsesync.entity.Turno;
import com.pulsesync.repository.NotificacionRepository;
import com.pulsesync.repository.TurnoRepository;
import com.pulsesync.service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link NotificacionService}. Las notificaciones viven
 * dentro del agregado {@code Turno} con cascade ALL: se persisten y eliminan
 * a través de su turno contenedor.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final TurnoRepository turnoRepository;
    private final NotificacionMapper notificacionMapper;

    @Override
    public NotificacionDTO crearParaTurno(Long turnoId, NotificacionDTO dto) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Turno con id " + turnoId));
        Notificacion notificacion = notificacionMapper.toEntity(dto);
        // El Turno compone sus Notificaciones (cascade ALL): se persiste al guardar el turno
        turno.getNotificaciones().add(notificacion);
        turnoRepository.save(turno);
        return notificacionMapper.toDTO(notificacion);
    }

    @Override
    public NotificacionDTO actualizar(Long id, NotificacionDTO dto) {
        Notificacion notificacion = buscarEntidad(id);
        notificacionMapper.copiarDatos(notificacion, dto);
        return notificacionMapper.toDTO(notificacionRepository.save(notificacion));
    }

    @Override
    @Transactional(readOnly = true)
    public NotificacionDTO buscarPorId(Long id) {
        return notificacionMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionDTO> listarPorTurno(Long turnoId) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Turno con id " + turnoId));
        return turno.getNotificaciones().stream()
                .map(notificacionMapper::toDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!notificacionRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe una Notificacion con id " + id);
        }
        notificacionRepository.deleteById(id);
    }

    @Override
    public void registrarResultadoEnvio(Long notificacionId, boolean exito) {
        if (notificacionId == null) {
            return;
        }
        notificacionRepository.findById(notificacionId).ifPresent(notificacion -> {
            notificacion.setEstadoNotificacion(
                    exito ? EstadoNotificacion.ENVIADA : EstadoNotificacion.FALLIDA);
            notificacion.setFechaEnvio(LocalDateTime.now());
            int previos = notificacion.getIntentos() != null ? notificacion.getIntentos() : 0;
            notificacion.setIntentos(previos + 1);
            notificacionRepository.save(notificacion);
        });
    }

    private Notificacion buscarEntidad(Long id) {
        return notificacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una Notificacion con id " + id));
    }
}
