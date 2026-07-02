package com.pulsesync.dto;

import java.time.LocalDate;

import com.pulsesync.enums.Genero;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.*
;

/**
 * DTO de un médico. Combina los campos heredados de {@code Persona} (nombre,
 * apellido, DNI, etc.) con los específicos del profesional (matrícula única y
 * especialización) más las referencias al usuario y la dirección.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicoDTO {

    private Long id;

    // Atributos heredados de Persona
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    private String apellido;

    private String telefono;

    @NotBlank(message = "El DNI es obligatorio")
    private String dni;

    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    private LocalDate fechaNacimiento;

    @NotNull(message = "El género es obligatorio")
    private Genero genero;

    private Long usuarioId;
    private Long direccionId;

    // Atributos propios de Medico
    @NotBlank(message = "La matrícula es obligatoria")
    private String matricula;

    @NotBlank(message = "La especialización es obligatoria")
    private String especializacion;
}
