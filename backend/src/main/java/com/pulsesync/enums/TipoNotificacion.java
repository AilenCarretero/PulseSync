package com.pulsesync.enums;

/**
 * Eventos del sistema que disparan el envío de una notificación: confirmación
 * o cancelación de un turno, recordatorio del día, aviso de que un resultado de
 * estudio quedó disponible y comprobante de un pago acreditado.
 *
 * <p>{@link #RECORDATORIO_72HS} es un valor heredado: el recordatorio automático
 * vigente es el del día ({@link #RECORDATORIO_DIA}, disparado por la tarea
 * programada de n8n). Se conserva por compatibilidad con datos históricos.</p>
 */
public enum TipoNotificacion {
    CONFIRMACION_TURNO,
    /** Heredado / no se emite actualmente. Ver Javadoc de la clase. */
    RECORDATORIO_72HS,
    RECORDATORIO_DIA,
    CANCELACION,
    RESULTADO_DISPONIBLE,
    COMPROBANTE_PAGO
}
