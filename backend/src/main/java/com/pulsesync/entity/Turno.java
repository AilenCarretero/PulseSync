package com.pulsesync.entity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import com.pulsesync.enums.EstadoTurno;
import com.pulsesync.enums.TipoEstudio;
import com.pulsesync.enums.TipoTurno;
import jakarta.persistence.*;
import lombok.*;

/**
 * Turno: núcleo transaccional del sistema.
 *
 * <p><b>Garantía de unicidad de cupo (CP-01):</b> un médico no puede tener dos
 * turnos NO cancelados en el mismo {@code (fecha, hora)}. Esta regla se garantiza
 * a nivel de base de datos con un <i>índice único parcial</i> de PostgreSQL que
 * excluye los turnos {@code CANCELADO}
 * (ver {@code src/main/resources/db/indice_unico_turno_slot.sql}).</p>
 *
 * <p>No se usa {@code @UniqueConstraint} de JPA a propósito: crearía una
 * restricción única sobre TODAS las filas (incluidas las CANCELADO) y bloquearía
 * volver a reservar un horario que quedó libre al cancelarse, comportamiento que
 * sí permite {@code TurnoServiceImpl#agendar}. JPA no puede declarar índices
 * parciales (con cláusula {@code WHERE}), por eso la garantía vive en el script SQL.</p>
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(
        name = "turno",
        indexes = {
                @Index(name = "idx_turno_paciente", columnList = "paciente_id"),
                @Index(name = "idx_turno_fecha", columnList = "fecha")
        }
)
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descripcion;

    private LocalDate fecha;

    private LocalTime hora;

    @Enumerated(EnumType.STRING)
    private EstadoTurno estadoTurno;

    @Enumerated(EnumType.STRING)
    private TipoTurno tipoTurno;

    /** Solo se completa cuando {@code tipoTurno = ESTUDIO}: indica qué estudio es (para el precio). */
    @Enumerated(EnumType.STRING)
    private TipoEstudio tipoEstudio;

    private Integer duracionTurno;

    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    @ManyToOne
    @JoinColumn(name = "medico_id")
    private Medico medico;

    @ManyToOne
    @JoinColumn(name = "centro_medico_id")
    private CentroMedico centroMedico;

    @OneToOne
    @JoinColumn(name = "pago_id")
    private Pago pago;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "turno_id")
    private Set<Notificacion> notificaciones = new HashSet<>();
}
