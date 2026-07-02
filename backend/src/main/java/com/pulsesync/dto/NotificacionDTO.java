package com.pulsesync.dto;

import java.time.LocalDateTime;

import com.pulsesync.enums.CanalNotificacion;
import com.pulsesync.enums.EstadoNotificacion;
import com.pulsesync.enums.TipoNotificacion;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * DTO de una notificación: tipo (confirmación, recordatorio, etc.), canal por
 * el que se envía (por ahora solo email), estado, fecha de envío y cantidad de
 * reintentos realizados.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionDTO {

    private Long id;

    @NotNull(message = "El tipo de notificación es obligatorio")
    private TipoNotificacion tipoNotificacion;

    @NotNull(message = "El canal de notificación es obligatorio")
    private CanalNotificacion canalNotificacion;

    private EstadoNotificacion estadoNotificacion;
    private LocalDateTime fechaEnvio;
    private Integer intentos;
}
