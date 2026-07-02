package com.pulsesync.service.impl;

import java.math.BigDecimal;
import java.util.List;

import com.pulsesync.dto.PrecioDTO;
import com.pulsesync.dto.PrecioEstudioDTO;
import com.pulsesync.entity.Precio;
import com.pulsesync.entity.PrecioEstudio;
import com.pulsesync.enums.TipoEstudio;
import com.pulsesync.enums.TipoTurno;
import com.pulsesync.repository.PrecioEstudioRepository;
import com.pulsesync.repository.PrecioRepository;
import com.pulsesync.service.PrecioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link PrecioService}. Hay un precio por tipo de turno y uno
 * por tipo de estudio; el administrador los edita desde el panel y, si todavía
 * no existen, se crean al guardar (upsert).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PrecioServiceImpl implements PrecioService {

    private final PrecioRepository precioRepository;
    private final PrecioEstudioRepository precioEstudioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PrecioDTO> listar() {
        return precioRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrecioEstudioDTO> listarEstudios() {
        return precioEstudioRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public PrecioDTO actualizarMonto(TipoTurno tipoTurno, BigDecimal monto) {
        // Upsert: si todavía no hay precio para ese tipo de turno, se crea.
        Precio precio = precioRepository.findByTipoTurno(tipoTurno)
                .orElseGet(() -> {
                    Precio nuevo = new Precio();
                    nuevo.setTipoTurno(tipoTurno);
                    return nuevo;
                });
        precio.setMonto(monto);
        return toDTO(precioRepository.save(precio));
    }

    @Override
    public PrecioEstudioDTO actualizarMontoEstudio(TipoEstudio tipoEstudio, BigDecimal monto) {
        // Upsert: si todavía no hay precio para ese estudio, se crea.
        PrecioEstudio precio = precioEstudioRepository.findByTipoEstudio(tipoEstudio)
                .orElseGet(() -> {
                    PrecioEstudio nuevo = new PrecioEstudio();
                    nuevo.setTipoEstudio(tipoEstudio);
                    return nuevo;
                });
        precio.setMonto(monto);
        return toDTO(precioEstudioRepository.save(precio));
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal precioPara(TipoTurno tipoTurno, TipoEstudio tipoEstudio) {
        if (tipoTurno == TipoTurno.ESTUDIO && tipoEstudio != null) {
            return precioEstudioRepository.findByTipoEstudio(tipoEstudio)
                    .map(PrecioEstudio::getMonto)
                    .orElse(BigDecimal.ZERO);
        }
        return precioRepository.findByTipoTurno(tipoTurno)
                .map(Precio::getMonto)
                .orElse(BigDecimal.ZERO);
    }

    private PrecioDTO toDTO(Precio precio) {
        return new PrecioDTO(precio.getId(), precio.getTipoTurno(), precio.getMonto());
    }

    private PrecioEstudioDTO toDTO(PrecioEstudio precio) {
        return new PrecioEstudioDTO(precio.getId(), precio.getTipoEstudio(), precio.getMonto());
    }
}
