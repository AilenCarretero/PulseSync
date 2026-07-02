package com.pulsesync.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.pulsesync.enums.TipoEstudio;
import jakarta.persistence.*;
import lombok.*;

/**
 * Estudio cardiológico realizado a un paciente (ECG, ecodoppler, Holter, etc.).
 * Forma parte de la historia clínica y puede tener vinculado un {@link Informe}
 * con la lectura del profesional y el turno en el que se generó.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "estudio")
public class Estudio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoEstudio tipoEstudio;

    private LocalDate fechaEstudio;

    private String rutaEstudio;

    private String observaciones;

    private LocalDateTime fechaCreacion;

    @OneToOne
    @JoinColumn(name = "informe_id")
    private Informe informe;

    @ManyToOne
    @JoinColumn(name = "turno_id")
    private Turno turno;
}
