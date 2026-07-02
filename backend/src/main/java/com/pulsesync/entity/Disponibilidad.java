package com.pulsesync.entity;

import java.time.LocalTime;

import com.pulsesync.enums.DiaSemana;
import jakarta.persistence.*;
import lombok.*;

/**
 * Franja horaria que el médico habilita para atender en un día de la semana.
 * Define la hora de inicio y fin de atención y la duración de cada turno; a
 * partir de esos datos el sistema genera los cupos disponibles que el paciente
 * puede reservar.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "disponibilidad")
public class Disponibilidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private DiaSemana diaSemana;

    private LocalTime horaInicio;

    private LocalTime horaFin;

    private Integer duracionTurno;

    private Boolean activo;
}
