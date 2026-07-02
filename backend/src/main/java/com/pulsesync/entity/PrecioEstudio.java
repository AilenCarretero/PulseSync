package com.pulsesync.entity;

import java.math.BigDecimal;

import com.pulsesync.enums.TipoEstudio;
import jakarta.persistence.*;
import lombok.*;

/**
 * Precio vigente para un tipo de estudio (Holter, ergometría, ECG, etc.). Hay
 * una fila por {@link TipoEstudio} y el administrador puede editar el monto. Al
 * reservar un turno de tipo ESTUDIO, el {@code Pago} toma su monto de aquí.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "tarifa_estudio")
public class PrecioEstudio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true)
    private TipoEstudio tipoEstudio;

    @Column(precision = 12, scale = 2)
    private BigDecimal monto;
}
