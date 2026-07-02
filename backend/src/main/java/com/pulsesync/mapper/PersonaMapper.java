package com.pulsesync.mapper;

import com.pulsesync.dto.PersonaDTO;
import com.pulsesync.entity.Persona;
import org.springframework.stereotype.Component;

/**
 * Convierte cualquier {@link Persona} (médico o paciente) a {@link PersonaDTO}.
 * Incluye el nombre de la subclase en el campo {@code tipo} para que la UI
 * pueda diferenciar al vuelo si es Paciente o Medico.
 */
@Component
public class PersonaMapper {

    public PersonaDTO toDTO(Persona persona) {
        if (persona == null) {
            return null;
        }
        return new PersonaDTO(
                persona.getId(),
                persona.getNombre(),
                persona.getApellido(),
                persona.getTelefono(),
                persona.getDni(),
                persona.getFechaNacimiento(),
                persona.getGenero(),
                persona.getUsuario() != null ? persona.getUsuario().getId() : null,
                persona.getDireccion() != null ? persona.getDireccion().getId() : null,
                persona.getClass().getSimpleName() // Paciente o Medico
        );
    }
}
