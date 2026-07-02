package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.CentroMedicoDTO;

/**
 * Contrato del ABM del centro médico y de la asignación de médicos a su staff.
 */
public interface CentroMedicoService {

    CentroMedicoDTO crear(CentroMedicoDTO dto);

    CentroMedicoDTO actualizar(Long id, CentroMedicoDTO dto);

    CentroMedicoDTO buscarPorId(Long id);

    List<CentroMedicoDTO> listar();

    void eliminar(Long id);

    // Método para añadir un médico al centro médico.
    CentroMedicoDTO asignarMedico(Long centroMedicoId, Long medicoId);
}
