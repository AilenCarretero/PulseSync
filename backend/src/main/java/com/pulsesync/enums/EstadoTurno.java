package com.pulsesync.enums;

/**
 * Ciclo de vida de un turno.
 * <p>
 * {@code DISPONIBLE} indica un cupo libre generado por la disponibilidad del
 * médico; {@code PENDIENTE} un turno reservado por un paciente pero aún sin
 * confirmar (por ejemplo, a la espera del pago); {@code CONFIRMADO} un turno ya
 * confirmado por el administrador o el paciente (pago recibido / asistencia
 * confirmada); {@code CANCELADO}, {@code FINALIZADO} y {@code AUSENTE} son los
 * estados terminales (cancelado, atendido o el paciente no se presentó).
 */
public enum EstadoTurno {
    DISPONIBLE,
    PENDIENTE,
    CONFIRMADO,
    CANCELADO,
    FINALIZADO,
    AUSENTE
}
