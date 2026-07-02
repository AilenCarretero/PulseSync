package com.pulsesync.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Representación de transporte de un {@code Informe} médico entre la API y el
 * frontend. Lleva la lectura del profesional, la fecha de emisión, la ruta al
 * PDF y el id del estudio asociado (si existe).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InformeDTO {

    private Long id;

    private String anotaciones;

    @NotNull(message = "La fecha de emisión es obligatoria")
    private LocalDateTime fechaEmision;

    private String rutaInforme;
    private Long estudioId;
}
