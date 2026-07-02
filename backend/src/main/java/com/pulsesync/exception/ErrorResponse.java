package com.pulsesync.exception;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.*;

/**
 * Estructura uniforme con la que la API devuelve cualquier error (404, 409,
 * 422, validación de campos, etc.). El campo {@code erroresValidacion} solo
 * se rellena cuando la causa son violaciones de las anotaciones de Bean
 * Validation; en el resto de los casos viaja {@code null}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String mensaje;
    private Map<String, String> erroresValidacion;
}
