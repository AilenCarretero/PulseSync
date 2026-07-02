package com.pulsesync.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.pulsesync.enums.EstadoPago;
import com.pulsesync.enums.MetodoPago;
import com.pulsesync.enums.ProveedorPago;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * DTO de un pago. Lleva monto, método, estado y los identificadores externos
 * (proveedor y nro. de transacción) usados para conciliar la operación con la
 * pasarela.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PagoDTO {

    private Long id;

    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser mayor a 0")
    private BigDecimal monto;

    private LocalDateTime fechaPago;

    @NotNull(message = "El método de pago es obligatorio")
    private MetodoPago metodoPago;

    @NotNull(message = "El estado de pago es obligatorio")
    private EstadoPago estadoPago;

    private String idTransaccionExterno;
    private ProveedorPago proveedorPago;
    private String codigoQR;
    private LocalDateTime fechaAcreditacion;
}
