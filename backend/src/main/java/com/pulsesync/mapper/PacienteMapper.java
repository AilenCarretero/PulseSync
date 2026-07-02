package com.pulsesync.mapper;

import com.pulsesync.dto.PacienteDTO;
import com.pulsesync.entity.Paciente;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Paciente} y {@link PacienteDTO}. Mezcla los datos de
 * la persona con los clínicos (alergias, medicación, peso, altura) y devuelve
 * por id las relaciones con usuario, dirección e historia clínica.
 */
@Component
public class PacienteMapper {

    public PacienteDTO toDTO(Paciente paciente) {
        if (paciente == null) {
            return null;
        }
        return new PacienteDTO(
                paciente.getId(),
                paciente.getNombre(),
                paciente.getApellido(),
                paciente.getTelefono(),
                paciente.getDni(),
                paciente.getFechaNacimiento(),
                paciente.getGenero(),
                paciente.getUsuario() != null ? paciente.getUsuario().getId() : null,
                paciente.getDireccion() != null ? paciente.getDireccion().getId() : null,
                paciente.getAlergias(),
                paciente.getMedicacion(),
                paciente.getPeso(),
                paciente.getAltura(),
                paciente.getHistoriaClinica() != null ? paciente.getHistoriaClinica().getId() : null
        );
    }

    /**
     * Mapea solo los atributos escalares. Las relaciones las resuelve el service por id.
     */
    public Paciente toEntity(PacienteDTO dto) {
        if (dto == null) {
            return null;
        }
        Paciente paciente = new Paciente();
        copiarDatos(paciente, dto);
        return paciente;
    }

    public void copiarDatos(Paciente paciente, PacienteDTO dto) {
        paciente.setNombre(dto.getNombre());
        paciente.setApellido(dto.getApellido());
        paciente.setTelefono(dto.getTelefono());
        paciente.setDni(dto.getDni());
        paciente.setFechaNacimiento(dto.getFechaNacimiento());
        paciente.setGenero(dto.getGenero());
        paciente.setAlergias(dto.getAlergias());
        paciente.setMedicacion(dto.getMedicacion());
        paciente.setPeso(dto.getPeso());
        paciente.setAltura(dto.getAltura());
    }
}
