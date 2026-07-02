package com.pulsesync.dto;

import lombok.*;

/**
 * Proyección que devuelve el endpoint de estadísticas con el ranking de
 * profesionales más demandados: identidad del médico, especialización y la
 * cantidad de turnos que tiene asignados en el período consultado.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfesionalDemandadoDTO {

    private Long medicoId;
    private String nombre;
    private String apellido;
    private String especializacion;
    private Long cantidadTurnos;
}
