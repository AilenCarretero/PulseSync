package com.pulsesync.mapper;

import com.pulsesync.dto.CentroMedicoDTO;
import com.pulsesync.entity.CentroMedico;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link CentroMedico} y {@link CentroMedicoDTO}. Expone el
 * id de la dirección asociada en lugar del objeto completo.
 */
@Component
public class CentroMedicoMapper {

    public CentroMedicoDTO toDTO(CentroMedico centroMedico) {
        if (centroMedico == null) {
            return null;
        }
        return new CentroMedicoDTO(
                centroMedico.getId(),
                centroMedico.getNombre(),
                centroMedico.getRazonSocial(),
                centroMedico.getTelefono(),
                centroMedico.getEmail(),
                centroMedico.getHorarioApertura(),
                centroMedico.getHorarioCierre(),
                centroMedico.getDireccion() != null ? centroMedico.getDireccion().getId() : null
        );
    }

    public CentroMedico toEntity(CentroMedicoDTO dto) {
        if (dto == null) {
            return null;
        }
        CentroMedico centroMedico = new CentroMedico();
        copiarDatos(centroMedico, dto);
        return centroMedico;
    }

    public void copiarDatos(CentroMedico centroMedico, CentroMedicoDTO dto) {
        centroMedico.setNombre(dto.getNombre());
        centroMedico.setRazonSocial(dto.getRazonSocial());
        centroMedico.setTelefono(dto.getTelefono());
        centroMedico.setEmail(dto.getEmail());
        centroMedico.setHorarioApertura(dto.getHorarioApertura());
        centroMedico.setHorarioCierre(dto.getHorarioCierre());
    }
}
