package com.pulsesync.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.*;

/**
 * Hueco libre en la agenda de un médico. Es el resultado de combinar las
 * disponibilidades del profesional con los turnos ya reservados, y lo que el
 * paciente ve como "horarios disponibles" al momento de reservar.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SlotDisponibleDTO {

    private LocalDate fecha;
    private LocalTime hora;
    private Integer duracionMinutos;
}
