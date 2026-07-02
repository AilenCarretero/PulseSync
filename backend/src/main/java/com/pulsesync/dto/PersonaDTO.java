package com.pulsesync.dto;

import java.time.LocalDate;

import com.pulsesync.enums.Genero;
import lombok.*;

/**
 * Proyección unificada de una persona (médico o paciente). El campo
 * {@code tipo} discrimina la subclase concreta para que el frontend pueda
 * mostrar los datos correspondientes sin tener que conocer la jerarquía JPA.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonaDTO {

    private Long id;
    private String nombre;
    private String apellido;
    private String telefono;
    private String dni;
    private LocalDate fechaNacimiento;
    private Genero genero;
    private Long usuarioId;
    private Long direccionId;
    private String tipo;
}
