package com.pulsesync.mapper;

import com.pulsesync.dto.NotificacionDTO;
import com.pulsesync.entity.Notificacion;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Notificacion} y {@link NotificacionDTO}. Traduce los
 * datos del aviso (tipo, canal, estado, intentos) en ambos sentidos.
 */
@Component
public class NotificacionMapper {

    public NotificacionDTO toDTO(Notificacion notificacion) {
        if (notificacion == null) {
            return null;
        }
        return new NotificacionDTO(
                notificacion.getId(),
                notificacion.getTipoNotificacion(),
                notificacion.getCanalNotificacion(),
                notificacion.getEstadoNotificacion(),
                notificacion.getFechaEnvio(),
                notificacion.getIntentos()
        );
    }

    public Notificacion toEntity(NotificacionDTO dto) {
        if (dto == null) {
            return null;
        }
        Notificacion notificacion = new Notificacion();
        copiarDatos(notificacion, dto);
        return notificacion;
    }

    public void copiarDatos(Notificacion notificacion, NotificacionDTO dto) {
        notificacion.setTipoNotificacion(dto.getTipoNotificacion());
        notificacion.setCanalNotificacion(dto.getCanalNotificacion());
        notificacion.setEstadoNotificacion(dto.getEstadoNotificacion());
        notificacion.setFechaEnvio(dto.getFechaEnvio());
        notificacion.setIntentos(dto.getIntentos());
    }
}
