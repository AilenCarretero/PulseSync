package com.pulsesync.dto;

import java.math.BigDecimal;

import com.pulsesync.enums.TipoTurno;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

/**
 * DTO de una tarifa: el precio vigente para un tipo de turno.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrecioDTO {

    private Long id;

    private TipoTurno tipoTurno;

    @NotNull(message = "El monto es obligatorio")
    @PositiveOrZero(message = "El monto no puede ser negativo")
    private BigDecimal monto;
}
