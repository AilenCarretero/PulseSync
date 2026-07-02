package com.pulsesync.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.*;

/**
 * Persona atendida por la clínica. Extiende {@link Persona} con datos clínicos
 * básicos (alergias, medicación habitual, peso, altura) y referencia a su
 * historia clínica, sus turnos y sus pagos.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "paciente")
public class Paciente extends Persona {

    private String alergias;

    private String medicacion;

    private Double peso;

    private Double altura;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "historia_clinica_id")
    private HistoriaClinica historiaClinica;

    @OneToMany(mappedBy = "paciente")
    private Set<Turno> turnos = new HashSet<>();

    @OneToMany
    @JoinColumn(name = "paciente_id")
    private Set<Pago> pagos = new HashSet<>();
}
