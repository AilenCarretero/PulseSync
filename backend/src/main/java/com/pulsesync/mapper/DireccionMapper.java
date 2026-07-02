package com.pulsesync.mapper;

import com.pulsesync.dto.DireccionDTO;
import com.pulsesync.entity.Direccion;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Direccion} y {@link DireccionDTO}. Es un mapeo
 * directo, sin relaciones que resolver.
 */
@Component
public class DireccionMapper {

    public DireccionDTO toDTO(Direccion direccion) {
        if (direccion == null) {
            return null;
        }
        return new DireccionDTO(
                direccion.getId(),
                direccion.getCalle(),
                direccion.getNumero(),
                direccion.getPiso(),
                direccion.getDepartamento(),
                direccion.getLocalidad(),
                direccion.getProvincia(),
                direccion.getPais()
        );
    }

    public Direccion toEntity(DireccionDTO dto) {
        if (dto == null) {
            return null;
        }
        Direccion direccion = new Direccion();
        direccion.setCalle(dto.getCalle());
        direccion.setNumero(dto.getNumero());
        direccion.setPiso(dto.getPiso());
        direccion.setDepartamento(dto.getDepartamento());
        direccion.setLocalidad(dto.getLocalidad());
        direccion.setProvincia(dto.getProvincia());
        direccion.setPais(dto.getPais());
        return direccion;
    }
}
