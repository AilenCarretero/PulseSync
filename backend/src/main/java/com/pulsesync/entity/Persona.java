package com.pulsesync.entity;

import java.time.LocalDate;

import com.pulsesync.enums.Genero;
import jakarta.persistence.*;
import lombok.*;

/**
 * Clase base abstracta para cualquier individuo registrado en el sistema
 * ({@link Medico} y {@link Paciente}). Centraliza los datos personales comunes
 * y la cuenta de {@link Usuario} con la que la persona inicia sesión.
 * <p>
 * Se mapea con estrategia {@code JOINED}: hay una tabla {@code persona} con los
 * campos comunes y una tabla por subclase con los datos específicos.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "persona")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String apellido;

    private String telefono;

    @Column(unique = true)
    private String dni;

    private LocalDate fechaNacimiento;

    @Enumerated(EnumType.STRING)
    private Genero genero;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "direccion_id")
    private Direccion direccion;
}
