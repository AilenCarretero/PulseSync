package com.pulsesync.mapper;

import com.pulsesync.dto.EstudioDTO;
import com.pulsesync.entity.Estudio;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Estudio} y {@link EstudioDTO}. Devuelve los ids del
 * informe y el turno asociados para que el frontend pueda enlazarlos.
 */
@Component
public class EstudioMapper {

    public EstudioDTO toDTO(Estudio estudio) {
        if (estudio == null) {
            return null;
        }
        return new EstudioDTO(
                estudio.getId(),
                estudio.getTipoEstudio(),
                estudio.getFechaEstudio(),
                estudio.getRutaEstudio(),
                estudio.getObservaciones(),
                estudio.getFechaCreacion(),
                estudio.getInforme() != null ? estudio.getInforme().getId() : null,
                estudio.getTurno() != null ? estudio.getTurno().getId() : null
        );
    }

    public Estudio toEntity(EstudioDTO dto) {
        if (dto == null) {
            return null;
        }
        Estudio estudio = new Estudio();
        copiarDatos(estudio, dto);
        return estudio;
    }

    public void copiarDatos(Estudio estudio, EstudioDTO dto) {
        estudio.setTipoEstudio(dto.getTipoEstudio());
        estudio.setFechaEstudio(dto.getFechaEstudio());
        estudio.setRutaEstudio(dto.getRutaEstudio());
        estudio.setObservaciones(dto.getObservaciones());
        estudio.setFechaCreacion(dto.getFechaCreacion());
    }
}
