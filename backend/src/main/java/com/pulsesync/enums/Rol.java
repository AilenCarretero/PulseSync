package com.pulsesync.enums;

/**
 * Roles del sistema usados por Spring Security para autorizar el acceso a los
 * endpoints. Cada usuario tiene exactamente uno asignado.
 */
public enum Rol {
    ADMIN,
    MEDICO,
    PACIENTE
}
