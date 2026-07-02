package com.pulsesync.mapper;

import com.pulsesync.dto.InformeDTO;
import com.pulsesync.entity.Informe;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Informe} y {@link InformeDTO}. Expone el id del
 * estudio asociado para que el frontend pueda navegar a su detalle.
 */
@Component
public class InformeMapper {

    public InformeDTO toDTO(Informe informe) {
        if (informe == null) {
            return null;
        }
        return new InformeDTO(
                informe.getId(),
                informe.getAnotaciones(),
                informe.getFechaEmision(),
                informe.getRutaInforme(),
                informe.getEstudio() != null ? informe.getEstudio().getId() : null
        );
    }

    public Informe toEntity(InformeDTO dto) {
        if (dto == null) {
            return null;
        }
        Informe informe = new Informe();
        copiarDatos(informe, dto);
        return informe;
    }

    public void copiarDatos(Informe informe, InformeDTO dto) {
        informe.setAnotaciones(dto.getAnotaciones());
        informe.setFechaEmision(dto.getFechaEmision());
        informe.setRutaInforme(dto.getRutaInforme());
    }
}
