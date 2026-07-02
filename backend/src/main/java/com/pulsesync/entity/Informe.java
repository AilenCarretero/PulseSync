package com.pulsesync.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

/**
 * Informe médico asociado opcionalmente a un {@link Estudio}: contiene las
 * anotaciones del profesional, la fecha de emisión y la ruta al PDF firmado.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "informe")
public class Informe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String anotaciones;

    private LocalDateTime fechaEmision;

    private String rutaInforme;

    @OneToOne(mappedBy = "informe")
    private Estudio estudio;
}
