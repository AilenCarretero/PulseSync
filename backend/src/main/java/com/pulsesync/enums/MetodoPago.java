package com.pulsesync.enums;

/**
 * Formas de pago aceptadas para abonar consultas o estudios.
 *
 * <p>El flujo de reserva vigente solo ofrece dos opciones al paciente:
 * {@link #EFECTIVO} (a pagar en el centro) y Mercado Pago, que se persiste como
 * {@link #QR}. Los valores {@link #TARJETA} y {@link #TRANSFERENCIA} se conservan
 * por compatibilidad con registros históricos y por si se reactivan esos medios,
 * pero hoy ningún portal los ofrece.</p>
 */
public enum MetodoPago {
    /** Pago en efectivo en el centro. En uso. */
    EFECTIVO,
    /** Pago online por Mercado Pago (Checkout Pro). En uso. */
    QR,
    /** Histórico / no ofrecido actualmente por la UI. */
    TARJETA,
    /** Histórico / no ofrecido actualmente por la UI. */
    TRANSFERENCIA
}
