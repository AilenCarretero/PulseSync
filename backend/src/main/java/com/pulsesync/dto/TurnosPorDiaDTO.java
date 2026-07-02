package com.pulsesync.dto;

import java.time.LocalDate;

import lombok.*;

/**
 * Punto de la serie temporal que alimenta el gráfico de turnos por día del
 * dashboard administrativo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TurnosPorDiaDTO {

    private LocalDate fecha;
    private Long cantidad;
}
