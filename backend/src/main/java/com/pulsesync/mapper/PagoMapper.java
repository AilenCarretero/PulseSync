package com.pulsesync.mapper;

import com.pulsesync.dto.PagoDTO;
import com.pulsesync.entity.Pago;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Pago} y {@link PagoDTO}. Mapea los campos contables
 * (monto, método, estado) y los identificadores que vinculan la operación con
 * la pasarela externa.
 */
@Component
public class PagoMapper {

    public PagoDTO toDTO(Pago pago) {
        if (pago == null) {
            return null;
        }
        return new PagoDTO(
                pago.getId(),
                pago.getMonto(),
                pago.getFechaPago(),
                pago.getMetodoPago(),
                pago.getEstadoPago(),
                pago.getIdTransaccionExterno(),
                pago.getProveedorPago(),
                pago.getCodigoQR(),
                pago.getFechaAcreditacion()
        );
    }

    public Pago toEntity(PagoDTO dto) {
        if (dto == null) {
            return null;
        }
        Pago pago = new Pago();
        copiarDatos(pago, dto);
        return pago;
    }

    public void copiarDatos(Pago pago, PagoDTO dto) {
        pago.setMonto(dto.getMonto());
        pago.setFechaPago(dto.getFechaPago());
        pago.setMetodoPago(dto.getMetodoPago());
        pago.setEstadoPago(dto.getEstadoPago());
        pago.setIdTransaccionExterno(dto.getIdTransaccionExterno());
        pago.setProveedorPago(dto.getProveedorPago());
        pago.setCodigoQR(dto.getCodigoQR());
        pago.setFechaAcreditacion(dto.getFechaAcreditacion());
    }
}
