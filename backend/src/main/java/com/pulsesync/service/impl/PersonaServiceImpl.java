package com.pulsesync.service.impl;

import java.util.List;

import com.pulsesync.dto.PersonaDTO;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.PersonaMapper;
import com.pulsesync.repository.PersonaRepository;
import com.pulsesync.service.PersonaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link PersonaService}. Solo lectura: busca personas por
 * email, DNI o coincidencia parcial de nombre y devuelve el DTO unificado.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PersonaServiceImpl implements PersonaService {

    private final PersonaRepository personaRepository;
    private final PersonaMapper personaMapper;

    @Override
    public PersonaDTO buscarPorEmail(String email) {
        return personaRepository.findByUsuarioEmail(email)
                .map(personaMapper::toDTO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una Persona con el email " + email));
    }

    @Override
    public PersonaDTO buscarPorDni(String dni) {
        return personaRepository.findByDni(dni)
                .map(personaMapper::toDTO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una Persona con el DNI " + dni));
    }

    @Override
    public List<PersonaDTO> buscarPorNombre(String nombre) {
        return personaRepository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(personaMapper::toDTO)
                .toList();
    }
}
