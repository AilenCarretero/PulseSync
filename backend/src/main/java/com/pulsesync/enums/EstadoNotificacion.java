package com.pulsesync.enums;

/**
 * Estado del envío de una notificación.
 * <p>
 * Permite distinguir las que aún no se procesaron ({@code PENDIENTE}), las que
 * llegaron al canal correctamente ({@code ENVIADA}) y las que el proveedor
 * rechazó o no pudo entregar ({@code FALLIDA}).
 */
public enum EstadoNotificacion {
    PENDIENTE,
    ENVIADA,
    FALLIDA
}
