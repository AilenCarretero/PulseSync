package com.pulsesync.dto;

import java.math.BigDecimal;

import com.pulsesync.enums.TipoEstudio;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

/**
 * DTO de una tarifa de estudio: el precio vigente para un tipo de estudio.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrecioEstudioDTO {

    private Long id;

    private TipoEstudio tipoEstudio;

    @NotNull(message = "El monto es obligatorio")
    @PositiveOrZero(message = "El monto no puede ser negativo")
    private BigDecimal monto;
}
