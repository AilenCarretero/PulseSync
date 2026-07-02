package com.pulsesync.mapper;

import com.pulsesync.dto.MedicoDTO;
import com.pulsesync.entity.Medico;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Medico} y {@link MedicoDTO}. Permite que la API hable
 * con el frontend usando ids para las relaciones (usuario, dirección) sin
 * exponer las entidades JPA completas.
 */
@Component
public class MedicoMapper {

    public MedicoDTO toDTO(Medico medico) {
        if (medico == null) {
            return null;
        }
        return new MedicoDTO(
                medico.getId(),
                medico.getNombre(),
                medico.getApellido(),
                medico.getTelefono(),
                medico.getDni(),
                medico.getFechaNacimiento(),
                medico.getGenero(),
                medico.getUsuario() != null ? medico.getUsuario().getId() : null,
                medico.getDireccion() != null ? medico.getDireccion().getId() : null,
                medico.getMatricula(),
                medico.getEspecializacion()
        );
    }

    /**
     * Mapea solo los atributos escalares. Las relaciones (usuario y direccion)
     * las resuelve el service a partir de los ids del DTO.
     */
    public Medico toEntity(MedicoDTO dto) {
        if (dto == null) {
            return null;
        }
        Medico medico = new Medico();
        copiarDatos(medico, dto);
        return medico;
    }

    public void copiarDatos(Medico medico, MedicoDTO dto) {
        medico.setNombre(dto.getNombre());
        medico.setApellido(dto.getApellido());
        medico.setTelefono(dto.getTelefono());
        medico.setDni(dto.getDni());
        medico.setFechaNacimiento(dto.getFechaNacimiento());
        medico.setGenero(dto.getGenero());
        medico.setMatricula(dto.getMatricula());
        medico.setEspecializacion(dto.getEspecializacion());
    }
}
