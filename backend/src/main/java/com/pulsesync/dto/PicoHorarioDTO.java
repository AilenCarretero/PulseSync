package com.pulsesync.dto;

import lombok.*;

/**
 * Item de la estadística "picos horarios": para una hora del día (0-23),
 * cuántos turnos concentra. Permite ver en qué franjas se acumula la demanda.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PicoHorarioDTO {

    private Integer hora;
    private Long cantidad;
}
