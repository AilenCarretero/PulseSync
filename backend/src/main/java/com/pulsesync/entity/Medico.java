package com.pulsesync.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.*;

/**
 * Profesional de la salud que atiende turnos. Extiende {@link Persona}
 * (estrategia JOINED) y agrega los datos del ejercicio: matrícula única,
 * especialización, agenda semanal de disponibilidades y los turnos asignados.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "medico")
public class Medico extends Persona {

    @Column(unique = true)
    private String matricula;

    private String especializacion;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "medico_id")
    private Set<Disponibilidad> disponibilidades = new HashSet<>();

    @OneToMany(mappedBy = "medico")
    private Set<Turno> turnos = new HashSet<>();
}
