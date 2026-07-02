package com.pulsesync.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.pulsesync.dto.PagoDTO;
import com.pulsesync.enums.EstadoPago;
import com.pulsesync.enums.EstadoTurno;
import com.pulsesync.enums.MetodoPago;
import com.pulsesync.event.NotificacionTurnoPublisher;
import com.pulsesync.event.TurnoBroadcaster;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.PagoMapper;
import com.pulsesync.entity.Pago;
import com.pulsesync.entity.Turno;
import com.pulsesync.repository.PagoRepository;
import com.pulsesync.repository.TurnoRepository;
import com.pulsesync.service.PagoService;
import com.pulsesync.service.PrecioService;
import com.pulsesync.service.TurnoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link PagoService}. ABM directo de pagos contra el
 * repositorio; no acopla la conciliación con la pasarela, que se resuelve por
 * fuera (el id externo y el proveedor se guardan tal cual los manda el cliente).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PagoServiceImpl implements PagoService {

    private final PagoRepository pagoRepository;
    private final TurnoRepository turnoRepository;
    private final PrecioService precioService;
    private final TurnoService turnoService;
    private final NotificacionTurnoPublisher notificacionPublisher;
    private final TurnoBroadcaster turnoBroadcaster;
    private final PagoMapper pagoMapper;

    @Override
    public PagoDTO crear(PagoDTO dto) {
        Pago pago = pagoMapper.toEntity(dto);
        return pagoMapper.toDTO(pagoRepository.save(pago));
    }

    @Override
    public PagoDTO crearParaTurno(Long turnoId, MetodoPago metodoPago) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Turno con id " + turnoId));

        Pago pago = new Pago();
        pago.setMonto(precioService.precioPara(turno.getTipoTurno(), turno.getTipoEstudio()));
        pago.setMetodoPago(metodoPago);
        pago.setEstadoPago(EstadoPago.PENDIENTE);
        pago.setFechaPago(LocalDateTime.now());
        Pago guardado = pagoRepository.save(pago);

        // Vincula el pago al turno (lado dueño de la relación OneToOne).
        turno.setPago(guardado);
        turnoRepository.save(turno);

        return pagoMapper.toDTO(guardado);
    }

    @Override
    public PagoDTO actualizar(Long id, PagoDTO dto) {
        Pago pago = buscarEntidad(id);
        pagoMapper.copiarDatos(pago, dto);
        return pagoMapper.toDTO(pagoRepository.save(pago));
    }

    @Override
    @Transactional(readOnly = true)
    public PagoDTO buscarPorId(Long id) {
        return pagoMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> listar() {
        return pagoRepository.findAll().stream()
                .map(pagoMapper::toDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!pagoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe un Pago con id " + id);
        }
        pagoRepository.deleteById(id);
    }

    @Override
    public PagoDTO aprobar(Long pagoId) {
        Pago pago = buscarEntidad(pagoId);

        if (pago.getEstadoPago() == EstadoPago.APROBADO) {
            throw new IllegalStateException("El pago ya se encuentra aprobado");
        }

        pago.setEstadoPago(EstadoPago.APROBADO);
        pago.setFechaAcreditacion(LocalDateTime.now());
        Pago acreditado = pagoRepository.save(pago);

        // Si el pago está vinculado a un turno, emitimos el comprobante y, en el
        // mismo gesto, confirmamos el turno si todavía estaba pendiente: acreditar
        // el cobro y confirmar la cita son una sola acción para el administrador.
        turnoRepository.findByPagoId(pagoId).ifPresent(turno -> {
            notificacionPublisher.publicarComprobante(turno, acreditado);
            if (turno.getEstadoTurno() == EstadoTurno.PENDIENTE) {
                turnoService.confirmar(turno.getId());
            }
        });

        turnoBroadcaster.turnosCambiaron();
        return pagoMapper.toDTO(acreditado);
    }

    private Pago buscarEntidad(Long id) {
        return pagoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Pago con id " + id));
    }
}
