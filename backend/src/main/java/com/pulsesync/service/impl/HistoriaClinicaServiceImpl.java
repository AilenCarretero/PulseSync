package com.pulsesync.service.impl;

import java.util.Comparator;
import java.util.List;

import com.pulsesync.dto.EstudioDTO;
import com.pulsesync.dto.HistoriaClinicaDTO;
import com.pulsesync.dto.InformeDTO;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.EstudioMapper;
import com.pulsesync.mapper.HistoriaClinicaMapper;
import com.pulsesync.mapper.InformeMapper;
import com.pulsesync.entity.HistoriaClinica;
import com.pulsesync.entity.Paciente;
import com.pulsesync.repository.HistoriaClinicaRepository;
import com.pulsesync.repository.PacienteRepository;
import com.pulsesync.service.HistoriaClinicaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link HistoriaClinicaService}. La historia se crea
 * asociada a un paciente y se persiste por cascada desde él. Permite consultar
 * los estudios e informes ordenados por fecha descendente para construir la
 * línea de tiempo clínica.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class HistoriaClinicaServiceImpl implements HistoriaClinicaService {

    private final HistoriaClinicaRepository historiaClinicaRepository;
    private final PacienteRepository pacienteRepository;
    private final HistoriaClinicaMapper historiaClinicaMapper;
    private final EstudioMapper estudioMapper;
    private final InformeMapper informeMapper;

    @Override
    public HistoriaClinicaDTO crearParaPaciente(Long pacienteId, HistoriaClinicaDTO dto) {
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Paciente con id " + pacienteId));
        HistoriaClinica historiaClinica = historiaClinicaMapper.toEntity(dto);
        // El Paciente compone su HistoriaClinica (cascade ALL): al asociarla y guardar el paciente, se persiste.
        paciente.setHistoriaClinica(historiaClinica);
        // save() devuelve la entidad gestionada tras el merge; usamos ESA (no la instancia
        // transitoria local) para que la historia traiga el id generado por la base.
        Paciente guardado = pacienteRepository.save(paciente);
        return historiaClinicaMapper.toDTO(guardado.getHistoriaClinica());
    }

    @Override
    public HistoriaClinicaDTO actualizar(Long id, HistoriaClinicaDTO dto) {
        HistoriaClinica historiaClinica = buscarEntidad(id);
        historiaClinicaMapper.copiarDatos(historiaClinica, dto);
        return historiaClinicaMapper.toDTO(historiaClinicaRepository.save(historiaClinica));
    }

    @Override
    @Transactional(readOnly = true)
    public HistoriaClinicaDTO buscarPorId(Long id) {
        return historiaClinicaMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriaClinicaDTO> listar() {
        return historiaClinicaRepository.findAll().stream()
                .map(historiaClinicaMapper::toDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!historiaClinicaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe una HistoriaClinica con id " + id);
        }
        historiaClinicaRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public HistoriaClinicaDTO buscarPorPaciente(Long pacienteId) {
        HistoriaClinica historiaClinica = historiaClinicaRepository.findByPacienteId(pacienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El Paciente con id " + pacienteId + " no tiene una HistoriaClinica"));
        return historiaClinicaMapper.toDTO(historiaClinica);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudioDTO> listarEstudios(Long historiaClinicaId) {
        HistoriaClinica historiaClinica = buscarEntidad(historiaClinicaId);
        return historiaClinica.getEstudios().stream()
                .map(estudioMapper::toDTO)
                .sorted(Comparator.comparing(EstudioDTO::getFechaEstudio,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InformeDTO> listarInformes(Long historiaClinicaId) {
        HistoriaClinica historiaClinica = buscarEntidad(historiaClinicaId);
        return historiaClinica.getInformes().stream()
                .map(informeMapper::toDTO)
                .sorted(Comparator.comparing(InformeDTO::getFechaEmision,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private HistoriaClinica buscarEntidad(Long id) {
        return historiaClinicaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una HistoriaClinica con id " + id));
    }
}
