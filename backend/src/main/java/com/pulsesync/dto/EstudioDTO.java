package com.pulsesync.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.pulsesync.enums.TipoEstudio;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * DTO de un estudio cardiológico: tipo, fecha de realización, observaciones y
 * referencias al informe asociado y al turno en el que se generó.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstudioDTO {

    private Long id;

    @NotNull(message = "El tipo de estudio es obligatorio")
    private TipoEstudio tipoEstudio;

    @NotNull(message = "La fecha del estudio es obligatoria")
    private LocalDate fechaEstudio;

    private String rutaEstudio;
    private String observaciones;
    private LocalDateTime fechaCreacion;
    private Long informeId;
    private Long turnoId;
}
