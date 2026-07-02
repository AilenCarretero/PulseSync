package com.pulsesync.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * DTO de un domicilio. Refleja los campos de {@code Direccion} y se reutiliza
 * tanto para direcciones de personas como de centros médicos.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DireccionDTO {

    private Long id;

    @NotBlank(message = "La calle es obligatoria")
    private String calle;

    @NotBlank(message = "El número es obligatorio")
    private String numero;

    private String piso;
    private String departamento;

    @NotBlank(message = "La localidad es obligatoria")
    private String localidad;

    @NotBlank(message = "La provincia es obligatoria")
    private String provincia;

    @NotBlank(message = "El país es obligatorio")
    private String pais;
}
