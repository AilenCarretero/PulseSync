package com.pulsesync.entity;

import java.time.LocalDateTime;

import com.pulsesync.enums.CanalNotificacion;
import com.pulsesync.enums.EstadoNotificacion;
import com.pulsesync.enums.TipoNotificacion;
import jakarta.persistence.*;
import lombok.*;

/**
 * Aviso programado o ya enviado al paciente / médico (confirmación de turno,
 * recordatorio, cancelación, etc.). Registra el tipo, el canal por el que se
 * intentó entregar (por ahora solo email), su estado actual y la cantidad de
 * reintentos hechos por el sistema.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "notificacion")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoNotificacion tipoNotificacion;

    @Enumerated(EnumType.STRING)
    private CanalNotificacion canalNotificacion;

    @Enumerated(EnumType.STRING)
    private EstadoNotificacion estadoNotificacion;

    private LocalDateTime fechaEnvio;

    private Integer intentos;
}
