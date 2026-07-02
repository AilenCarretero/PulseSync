package com.pulsesync.mapper;

import com.pulsesync.dto.DisponibilidadDTO;
import com.pulsesync.entity.Disponibilidad;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Disponibilidad} y {@link DisponibilidadDTO}. Es un
 * mapeo directo de la franja horaria (día, horario, duración, flag activo).
 */
@Component
public class DisponibilidadMapper {

    public DisponibilidadDTO toDTO(Disponibilidad disponibilidad) {
        if (disponibilidad == null) {
            return null;
        }
        return new DisponibilidadDTO(
                disponibilidad.getId(),
                disponibilidad.getDiaSemana(),
                disponibilidad.getHoraInicio(),
                disponibilidad.getHoraFin(),
                disponibilidad.getDuracionTurno(),
                disponibilidad.getActivo()
        );
    }

    public Disponibilidad toEntity(DisponibilidadDTO dto) {
        if (dto == null) {
            return null;
        }
        Disponibilidad disponibilidad = new Disponibilidad();
        copiarDatos(disponibilidad, dto);
        return disponibilidad;
    }

    public void copiarDatos(Disponibilidad disponibilidad, DisponibilidadDTO dto) {
        disponibilidad.setDiaSemana(dto.getDiaSemana());
        disponibilidad.setHoraInicio(dto.getHoraInicio());
        disponibilidad.setHoraFin(dto.getHoraFin());
        disponibilidad.setDuracionTurno(dto.getDuracionTurno());
        disponibilidad.setActivo(dto.getActivo());
    }
}
