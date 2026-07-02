package com.pulsesync.dto;

import java.time.LocalTime;

import com.pulsesync.enums.DiaSemana;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * DTO de una franja de atención de un médico. Define qué día y entre qué
 * horas atiende, además de cuánto dura cada turno; el flag {@code activo}
 * permite "apagar" la franja sin borrarla.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DisponibilidadDTO {

    private Long id;

    @NotNull(message = "El día de la semana es obligatorio")
    private DiaSemana diaSemana;

    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria")
    private LocalTime horaFin;

    @Positive(message = "La duración del turno debe ser mayor a 0")
    private Integer duracionTurno;

    private Boolean activo;
}
