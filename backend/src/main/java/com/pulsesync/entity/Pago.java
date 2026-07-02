package com.pulsesync.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.pulsesync.enums.EstadoPago;
import com.pulsesync.enums.MetodoPago;
import com.pulsesync.enums.ProveedorPago;
import jakarta.persistence.*;
import lombok.*;

/**
 * Cobro asociado a un turno o estudio. Guarda el monto, la fecha, el método y
 * el estado del pago, además del identificador externo y proveedor de la
 * pasarela (p. ej. Mercado Pago) para conciliar la operación.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "pago")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(precision = 12, scale = 2)
    private BigDecimal monto;

    private LocalDateTime fechaPago;

    @Enumerated(EnumType.STRING)
    private MetodoPago metodoPago;

    @Enumerated(EnumType.STRING)
    private EstadoPago estadoPago;

    private String idTransaccionExterno;

    @Enumerated(EnumType.STRING)
    private ProveedorPago proveedorPago;

    private String codigoQR;

    private LocalDateTime fechaAcreditacion;
}
