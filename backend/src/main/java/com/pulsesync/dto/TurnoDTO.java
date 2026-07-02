package com.pulsesync.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.pulsesync.enums.EstadoTurno;
import com.pulsesync.enums.TipoEstudio;
import com.pulsesync.enums.TipoTurno;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * DTO transversal de un turno: lleva fecha/hora, tipo, estado, duración y los
 * ids de las entidades relacionadas (paciente, médico, centro, pago). Se usa
 * tanto para mostrar la agenda como para crear o modificar un turno.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TurnoDTO {

    private Long id;

    private String descripcion;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotNull(message = "La hora es obligatoria")
    private LocalTime hora;

    private EstadoTurno estadoTurno;

    @NotNull(message = "El tipo de turno es obligatorio")
    private TipoTurno tipoTurno;

    // Solo aplica cuando tipoTurno = ESTUDIO (define el precio del estudio).
    private TipoEstudio tipoEstudio;

    @Positive(message = "La duración debe ser mayor a 0")
    private Integer duracionTurno;

    private Long pacienteId;
    private Long medicoId;
    private Long centroMedicoId;
    private Long pagoId;
}
