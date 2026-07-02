package com.pulsesync.service.impl;

import java.util.List;

import com.pulsesync.dto.DireccionDTO;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.DireccionMapper;
import com.pulsesync.entity.Direccion;
import com.pulsesync.repository.DireccionRepository;
import com.pulsesync.service.DireccionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link DireccionService}. ABM directo del domicilio
 * reutilizable.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DireccionServiceImpl implements DireccionService {

    private final DireccionRepository direccionRepository;
    private final DireccionMapper direccionMapper;

    @Override
    public DireccionDTO crear(DireccionDTO dto) {
        Direccion direccion = direccionMapper.toEntity(dto);
        return direccionMapper.toDTO(direccionRepository.save(direccion));
    }

    @Override
    public DireccionDTO actualizar(Long id, DireccionDTO dto) {
        Direccion direccion = buscarEntidad(id);
        direccion.setCalle(dto.getCalle());
        direccion.setNumero(dto.getNumero());
        direccion.setPiso(dto.getPiso());
        direccion.setDepartamento(dto.getDepartamento());
        direccion.setLocalidad(dto.getLocalidad());
        direccion.setProvincia(dto.getProvincia());
        direccion.setPais(dto.getPais());
        return direccionMapper.toDTO(direccionRepository.save(direccion));
    }

    @Override
    @Transactional(readOnly = true)
    public DireccionDTO buscarPorId(Long id) {
        return direccionMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DireccionDTO> listar() {
        return direccionRepository.findAll().stream()
                .map(direccionMapper::toDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!direccionRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe una Direccion con id " + id);
        }
        direccionRepository.deleteById(id);
    }

    private Direccion buscarEntidad(Long id) {
        return direccionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una Direccion con id " + id));
    }
}
