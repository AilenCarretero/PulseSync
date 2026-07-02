package com.pulsesync.exception;

/**
 * Se lanza al intentar cancelar un turno sin respetar la regla de negocio de las 72 horas
 * (se exige al menos 72 hs de anticipación respecto del inicio del turno).
 * Se traduce a un HTTP 422 (Unprocessable Entity): la petición es válida en forma,
 * pero viola una regla de negocio.
 */
public class TurnoCanceladoFueraDePlazoException extends RuntimeException {

    public TurnoCanceladoFueraDePlazoException(String mensaje) {
        super(mensaje);
    }
}
