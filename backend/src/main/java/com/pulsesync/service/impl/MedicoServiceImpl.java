package com.pulsesync.service.impl;

import java.util.List;

import com.pulsesync.dto.MedicoDTO;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.MedicoMapper;
import com.pulsesync.entity.Medico;
import com.pulsesync.repository.DireccionRepository;
import com.pulsesync.repository.MedicoRepository;
import com.pulsesync.repository.UsuarioRepository;
import com.pulsesync.service.MedicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link MedicoService}. Se ocupa del ABM y de resolver
 * las relaciones por id (usuario y dirección) que llegan desde el DTO antes
 * de persistir.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MedicoServiceImpl implements MedicoService {

    private final MedicoRepository medicoRepository;
    private final UsuarioRepository usuarioRepository;
    private final DireccionRepository direccionRepository;
    private final MedicoMapper medicoMapper;

    @Override
    public MedicoDTO crear(MedicoDTO dto) {
        Medico medico = medicoMapper.toEntity(dto);
        asignarRelaciones(medico, dto);
        return medicoMapper.toDTO(medicoRepository.save(medico));
    }

    @Override
    public MedicoDTO actualizar(Long id, MedicoDTO dto) {
        Medico medico = buscarEntidad(id);
        medicoMapper.copiarDatos(medico, dto);
        asignarRelaciones(medico, dto);
        return medicoMapper.toDTO(medicoRepository.save(medico));
    }

    @Override
    @Transactional(readOnly = true)
    public MedicoDTO buscarPorId(Long id) {
        return medicoMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicoDTO> listar() {
        return medicoRepository.findAll().stream()
                .map(medicoMapper::toDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!medicoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe un Medico con id " + id);
        }
        medicoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicoDTO> buscarPorEspecialidad(String especializacion) {
        return medicoRepository.findByEspecializacion(especializacion).stream()
                .map(medicoMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MedicoDTO buscarPorMatricula(String matricula) {
        Medico medico = medicoRepository.findByMatricula(matricula)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un Medico con matricula " + matricula));
        return medicoMapper.toDTO(medico);
    }

    private void asignarRelaciones(Medico medico, MedicoDTO dto) {
        if (dto.getUsuarioId() != null) {
            medico.setUsuario(usuarioRepository.findById(dto.getUsuarioId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe un Usuario con id " + dto.getUsuarioId())));
        }
        if (dto.getDireccionId() != null) {
            medico.setDireccion(direccionRepository.findById(dto.getDireccionId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe una Direccion con id " + dto.getDireccionId())));
        }
    }

    private Medico buscarEntidad(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Medico con id " + id));
    }
}
