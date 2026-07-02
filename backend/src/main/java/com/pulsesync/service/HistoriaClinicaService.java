package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.EstudioDTO;
import com.pulsesync.dto.HistoriaClinicaDTO;
import com.pulsesync.dto.InformeDTO;

/**
 * Contrato de gestión de la historia clínica del paciente y de la consulta de
 * los estudios e informes asociados. El soft delete (Ley 26.529) lo dispara
 * indirectamente desde {@link PacienteService}.
 */
public interface HistoriaClinicaService {

    HistoriaClinicaDTO crearParaPaciente(Long pacienteId, HistoriaClinicaDTO dto);

    HistoriaClinicaDTO actualizar(Long id, HistoriaClinicaDTO dto);

    HistoriaClinicaDTO buscarPorId(Long id);

    List<HistoriaClinicaDTO> listar();

    void eliminar(Long id);

    // Método para obtener la historia clínica de un paciente.
    HistoriaClinicaDTO buscarPorPaciente(Long pacienteId);

    // Método para listar los estudios de una historia clínica.
    List<EstudioDTO> listarEstudios(Long historiaClinicaId);

    // Método para listar los informes de una historia clínica.
    List<InformeDTO> listarInformes(Long historiaClinicaId);
}
