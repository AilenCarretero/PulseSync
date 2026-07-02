package com.pulsesync.service.impl;

import java.util.List;

import com.pulsesync.dto.InformeDTO;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.InformeMapper;
import com.pulsesync.entity.HistoriaClinica;
import com.pulsesync.entity.Informe;
import com.pulsesync.repository.HistoriaClinicaRepository;
import com.pulsesync.repository.InformeRepository;
import com.pulsesync.service.InformeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link InformeService}. El informe se crea como parte del
 * agregado de la {@code HistoriaClinica} (cascade ALL): se asocia a la
 * historia y se persiste al guardarla.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class InformeServiceImpl implements InformeService {

    private final InformeRepository informeRepository;
    private final HistoriaClinicaRepository historiaClinicaRepository;
    private final InformeMapper informeMapper;

    @Override
    public InformeDTO crearParaHistoria(Long historiaClinicaId, InformeDTO dto) {
        HistoriaClinica historiaClinica = historiaClinicaRepository.findById(historiaClinicaId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una HistoriaClinica con id " + historiaClinicaId));
        Informe informe = informeMapper.toEntity(dto);
        // La HistoriaClinica compone sus Informes (cascade ALL): se persiste al guardar la historia
        historiaClinica.getInformes().add(informe);
        historiaClinicaRepository.save(historiaClinica);
        return informeMapper.toDTO(informe);
    }

    @Override
    public InformeDTO actualizar(Long id, InformeDTO dto) {
        Informe informe = buscarEntidad(id);
        informeMapper.copiarDatos(informe, dto);
        return informeMapper.toDTO(informeRepository.save(informe));
    }

    @Override
    @Transactional(readOnly = true)
    public InformeDTO buscarPorId(Long id) {
        return informeMapper.toDTO(buscarEntidad(id));
    }

    @Override
    public void eliminar(Long id) {
        if (!informeRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe un Informe con id " + id);
        }
        informeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InformeDTO> listarRecientes() {
        return informeRepository.findAllByOrderByFechaEmisionDesc().stream()
                .map(informeMapper::toDTO)
                .toList();
    }

    private Informe buscarEntidad(Long id) {
        return informeRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Informe con id " + id));
    }
}
