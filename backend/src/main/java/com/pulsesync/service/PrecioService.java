package com.pulsesync.service;

import java.math.BigDecimal;
import java.util.List;

import com.pulsesync.dto.PrecioDTO;
import com.pulsesync.dto.PrecioEstudioDTO;
import com.pulsesync.enums.TipoEstudio;
import com.pulsesync.enums.TipoTurno;

/**
 * Gestión de las tarifas (precio por tipo de turno y por tipo de estudio). El
 * admin las consulta y edita; el resto del sistema usa
 * {@link #precioPara(TipoTurno, TipoEstudio)} para conocer el monto a cobrar.
 */
public interface PrecioService {

    /** Lista las tarifas por tipo de turno (consulta, control, estudio genérico). */
    List<PrecioDTO> listar();

    /** Lista las tarifas por tipo de estudio (Holter, ergometría, etc.). */
    List<PrecioEstudioDTO> listarEstudios();

    /** Actualiza el monto de la tarifa de un tipo de turno (acción de admin). */
    PrecioDTO actualizarMonto(TipoTurno tipoTurno, BigDecimal monto);

    /** Actualiza el monto de la tarifa de un tipo de estudio (acción de admin). */
    PrecioEstudioDTO actualizarMontoEstudio(TipoEstudio tipoEstudio, BigDecimal monto);

    /**
     * Devuelve el precio a cobrar. Si el turno es un ESTUDIO y se indica el tipo
     * de estudio, usa la tarifa del estudio; en cualquier otro caso, la tarifa
     * del tipo de turno. Devuelve 0 si no hay tarifa configurada.
     */
    BigDecimal precioPara(TipoTurno tipoTurno, TipoEstudio tipoEstudio);
}
