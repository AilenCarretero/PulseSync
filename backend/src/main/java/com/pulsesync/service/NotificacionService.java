package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.NotificacionDTO;

/**
 * Contrato del manejo de notificaciones asociadas a un turno: alta, consulta
 * por turno, actualización de estado y baja.
 */
public interface NotificacionService {

    NotificacionDTO crearParaTurno(Long turnoId, NotificacionDTO dto);

    NotificacionDTO actualizar(Long id, NotificacionDTO dto);

    NotificacionDTO buscarPorId(Long id);

    List<NotificacionDTO> listarPorTurno(Long turnoId);

    void eliminar(Long id);

    /**
     * Registra el resultado de un intento de envío hecho por n8n: marca la
     * notificación como {@code ENVIADA} o {@code FALLIDA}, sella la fecha de
     * envío e incrementa el contador de intentos. Si la notificación no existe,
     * no hace nada (el envío no debe romper por esto).
     *
     * @param notificacionId id de la notificación a actualizar
     * @param exito          true si n8n confirmó el envío; false si falló
     */
    void registrarResultadoEnvio(Long notificacionId, boolean exito);
}
