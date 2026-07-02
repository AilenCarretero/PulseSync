package com.pulsesync.exception;

/**
 * Se lanza al intentar agendar un turno en un horario (médico + fecha + hora) que ya
 * está ocupado por otro turno activo. Se traduce a un HTTP 409 (Conflict).
 *
 * Esta excepción cubre dos situaciones:
 *   1. El chequeo previo del servicio detecta que el slot ya está tomado (caso normal).
 *   2. El índice único parcial de la base de datos rechaza un INSERT bajo concurrencia
 *      (dos reservas simultáneas del mismo horario): solo una gana, el resto recibe 409.
 */
public class HorarioNoDisponibleException extends RuntimeException {

    public HorarioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
