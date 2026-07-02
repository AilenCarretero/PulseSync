package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.PersonaDTO;

/**
 * Búsquedas transversales sobre cualquier {@code Persona} (médico o paciente).
 * Es de solo lectura: las altas y bajas viven en {@code MedicoService} y
 * {@code PacienteService}.
 */
public interface PersonaService {

    // Método para buscar personas por el email (solo lectura).
    PersonaDTO buscarPorEmail(String email);

    // Método para buscar personas por el DNI (solo lectura).
    PersonaDTO buscarPorDni(String dni);

    // Método para buscar personas por el nombre (solo lectura).
    List<PersonaDTO> buscarPorNombre(String nombre);
}
