package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.PagoDTO;
import com.pulsesync.enums.MetodoPago;

/**
 * Contrato del ABM de pagos (consultas y estudios cobrados). El vínculo entre
 * un pago y su turno se mantiene desde {@code TurnoService#vincularPago}.
 */
public interface PagoService {

    PagoDTO crear(PagoDTO dto);

    /**
     * Crea el pago de un turno tomando el monto de la tarifa vigente para su
     * tipo. El pago nace PENDIENTE y queda vinculado al turno; luego se acredita
     * con {@link #aprobar(Long)}.
     */
    PagoDTO crearParaTurno(Long turnoId, MetodoPago metodoPago);

    PagoDTO actualizar(Long id, PagoDTO dto);

    PagoDTO buscarPorId(Long id);

    List<PagoDTO> listar();

    void eliminar(Long id);

    /**
     * Acredita un pago: lo pasa a APROBADO, sella la fecha de acreditación y, si
     * está vinculado a un turno, dispara el comprobante hacia el paciente.
     * Funciona para cualquier método (efectivo, transferencia) o proveedor; la
     * pasarela real (Mercado Pago) simplemente llamará a esta misma lógica.
     */
    PagoDTO aprobar(Long pagoId);
}
