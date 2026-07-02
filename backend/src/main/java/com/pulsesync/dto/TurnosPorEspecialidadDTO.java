package com.pulsesync.dto;

import lombok.*;

/**
 * Item del gráfico de torta/barras "turnos por especialidad" del dashboard:
 * la especialización médica y cuántos turnos acumula.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TurnosPorEspecialidadDTO {

    private String especializacion;
    private Long cantidad;
}
