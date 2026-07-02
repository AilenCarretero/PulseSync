package com.pulsesync.entity;

import java.math.BigDecimal;

import com.pulsesync.enums.TipoTurno;
import jakarta.persistence.*;
import lombok.*;

/**
 * Precio vigente para un tipo de turno. Hay una fila por {@link TipoTurno}, y el
 * administrador puede editar el monto desde el panel (por ejemplo, ante una
 * actualización de precios). Al reservar un turno, el {@code Pago} toma su monto
 * de la tarifa correspondiente.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "tarifa")
public class Precio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true)
    private TipoTurno tipoTurno;

    @Column(precision = 12, scale = 2)
    private BigDecimal monto;
}
