package com.pulsesync.exception;

/**
 * Se lanza cuando se busca una entidad por su id (u otro identificador) y no existe.
 * En la capa de controllers se puede traducir a un HTTP 404 con un @RestControllerAdvice.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
