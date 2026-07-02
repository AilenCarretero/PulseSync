package com.pulsesync.entity;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad que representa al centro médico u organización a la que pertenecen
 * los profesionales y donde se agendan los turnos. Guarda los datos de contacto,
 * el horario de atención y las relaciones con su dirección, su staff de médicos
 * y la agenda de turnos.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "centro_medico")
public class CentroMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String razonSocial;

    private String telefono;

    private String email;

    private LocalTime horarioApertura;

    private LocalTime horarioCierre;

    @ManyToOne
    @JoinColumn(name = "direccion_id")
    private Direccion direccion;

    @OneToMany
    @JoinColumn(name = "centro_medico_id")
    private Set<Medico> medicos = new HashSet<>();

    @OneToMany(mappedBy = "centroMedico")
    private Set<Turno> turnos = new HashSet<>();
}
