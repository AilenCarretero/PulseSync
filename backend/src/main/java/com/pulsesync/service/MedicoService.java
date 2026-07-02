package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.MedicoDTO;

/**
 * Contrato del ABM de médicos. Suma búsquedas usadas por el portal (por
 * matrícula única, por especialización) además del CRUD básico.
 */
public interface MedicoService {

    MedicoDTO crear(MedicoDTO dto);

    MedicoDTO actualizar(Long id, MedicoDTO dto);

    MedicoDTO buscarPorId(Long id);

    List<MedicoDTO> listar();

    void eliminar(Long id);

    // Método para buscar médicos por su especialidad.
    List<MedicoDTO> buscarPorEspecialidad(String especializacion);

    // Método para buscar médicos por su número de matricula.
    MedicoDTO buscarPorMatricula(String matricula);
}
