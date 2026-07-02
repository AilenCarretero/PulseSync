package com.pulsesync.service.impl;

import java.util.List;

import com.pulsesync.dto.CentroMedicoDTO;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.CentroMedicoMapper;
import com.pulsesync.entity.CentroMedico;
import com.pulsesync.entity.Medico;
import com.pulsesync.repository.CentroMedicoRepository;
import com.pulsesync.repository.DireccionRepository;
import com.pulsesync.repository.MedicoRepository;
import com.pulsesync.service.CentroMedicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link CentroMedicoService}. Maneja el ABM del centro y
 * la incorporación de médicos al staff (relación many-to-many vía colección
 * en {@code CentroMedico}).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CentroMedicoServiceImpl implements CentroMedicoService {

    private final CentroMedicoRepository centroMedicoRepository;
    private final DireccionRepository direccionRepository;
    private final MedicoRepository medicoRepository;
    private final CentroMedicoMapper centroMedicoMapper;

    @Override
    public CentroMedicoDTO crear(CentroMedicoDTO dto) {
        CentroMedico centroMedico = centroMedicoMapper.toEntity(dto);
        asignarDireccion(centroMedico, dto);
        return centroMedicoMapper.toDTO(centroMedicoRepository.save(centroMedico));
    }

    @Override
    public CentroMedicoDTO actualizar(Long id, CentroMedicoDTO dto) {
        CentroMedico centroMedico = buscarEntidad(id);
        centroMedicoMapper.copiarDatos(centroMedico, dto);
        asignarDireccion(centroMedico, dto);
        return centroMedicoMapper.toDTO(centroMedicoRepository.save(centroMedico));
    }

    @Override
    @Transactional(readOnly = true)
    public CentroMedicoDTO buscarPorId(Long id) {
        return centroMedicoMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CentroMedicoDTO> listar() {
        return centroMedicoRepository.findAll().stream()
                .map(centroMedicoMapper::toDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!centroMedicoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe un CentroMedico con id " + id);
        }
        centroMedicoRepository.deleteById(id);
    }

    @Override
    public CentroMedicoDTO asignarMedico(Long centroMedicoId, Long medicoId) {
        CentroMedico centroMedico = buscarEntidad(centroMedicoId);
        Medico medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Medico con id " + medicoId));
        centroMedico.getMedicos().add(medico);
        return centroMedicoMapper.toDTO(centroMedicoRepository.save(centroMedico));
    }

    private void asignarDireccion(CentroMedico centroMedico, CentroMedicoDTO dto) {
        if (dto.getDireccionId() != null) {
            centroMedico.setDireccion(direccionRepository.findById(dto.getDireccionId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe una Direccion con id " + dto.getDireccionId())));
        }
    }

    private CentroMedico buscarEntidad(Long id) {
        return centroMedicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un CentroMedico con id " + id));
    }
}
