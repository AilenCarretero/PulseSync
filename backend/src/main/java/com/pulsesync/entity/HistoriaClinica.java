package com.pulsesync.entity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.*;

/**
 * Carpeta clínica del paciente: agrupa todos los estudios e informes generados
 * a lo largo del tiempo más una observación general del profesional. Aplica
 * <em>soft delete</em> (Ley 26.529): al dar de baja al paciente la historia se
 * inactiva y se conserva 10 años antes de poder ser purgada.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "historia_clinica")
public class HistoriaClinica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate fechaCreacion;

    private String observacionGeneral;

    private String rutaHistoriaPDF;

    /**
     * Soft delete (Ley 26.529): al dar de baja al paciente, la historia queda
     * inactiva por 10 años antes del borrado definitivo. {@code true} mientras
     * la historia esté vigente.
     */
    @Column(nullable = false)
    private boolean activa = true;

    /**
     * Fecha en la que la historia pasó al estado inactivo. {@code null}
     * mientras la historia esté activa. Junto con {@link #activa} se usa para
     * detectar las historias que ya superaron los 10 años obligatorios y
     * pueden purgarse definitivamente.
     */
    private LocalDate fechaInactivacion;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "historia_clinica_id")
    private Set<Estudio> estudios = new HashSet<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "historia_clinica_id")
    private Set<Informe> informes = new HashSet<>();
}
