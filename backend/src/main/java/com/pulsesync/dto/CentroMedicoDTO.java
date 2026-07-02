package com.pulsesync.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * DTO del centro médico: datos comerciales, de contacto, horario de atención
 * y la referencia a la dirección. Es el formato que viaja en el ABM del
 * centro y al asociar profesionales.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CentroMedicoDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "La razón social es obligatoria")
    private String razonSocial;

    private String telefono;

    @Email(message = "El email no tiene un formato válido")
    private String email;

    private LocalTime horarioApertura;
    private LocalTime horarioCierre;
    private Long direccionId;
}
