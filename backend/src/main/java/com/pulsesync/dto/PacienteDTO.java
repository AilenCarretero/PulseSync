package com.pulsesync.dto;

import java.time.LocalDate;

import com.pulsesync.enums.Genero;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * DTO de un paciente. Combina los campos heredados de {@code Persona} con los
 * datos clínicos básicos (alergias, medicación habitual, peso, altura) y la
 * referencia a su historia clínica.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PacienteDTO {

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

    // Atributos propios de Paciente
    private String alergias;
    private String medicacion;

    @Positive(message = "El peso debe ser mayor a 0")
    private Double peso;

    @Positive(message = "La altura debe ser mayor a 0")
    private Double altura;

    private Long historiaClinicaId;
}
