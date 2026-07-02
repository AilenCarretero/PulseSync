package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.PacienteDTO;

/**
 * Contrato del ABM de pacientes. El alta crea también su cuenta de usuario y,
 * cuando corresponde, su historia clínica.
 */
public interface PacienteService {

    PacienteDTO crear(PacienteDTO dto);

    PacienteDTO actualizar(Long id, PacienteDTO dto);

    PacienteDTO buscarPorId(Long id);

    List<PacienteDTO> listar();

    void eliminar(Long id);
}
