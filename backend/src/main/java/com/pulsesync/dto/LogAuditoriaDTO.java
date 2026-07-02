package com.pulsesync.dto;

import java.time.LocalDateTime;

import lombok.*;

/**
 * Vista de solo lectura de un registro de auditoría, expuesta al ADMIN para
 * revisar quién accedió a qué recurso, desde qué IP y cuándo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LogAuditoriaDTO {

    private Long id;
    private String usuarioEmail;
    private String accion;
    private String recursoTipo;
    private Long recursoId;
    private String ipOrigen;
    private LocalDateTime timestamp;
}
