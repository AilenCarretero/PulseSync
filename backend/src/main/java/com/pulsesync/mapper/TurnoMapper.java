package com.pulsesync.mapper;

import com.pulsesync.dto.TurnoDTO;
import com.pulsesync.entity.Turno;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Turno} y {@link TurnoDTO}. Trabaja siempre por ids
 * para las relaciones (paciente, médico, centro, pago) — el service se ocupa
 * de hidratar las entidades reales cuando hay que persistirlas.
 */
@Component
public class TurnoMapper {

    public TurnoDTO toDTO(Turno turno) {
        if (turno == null) {
            return null;
        }
        return new TurnoDTO(
                turno.getId(),
                turno.getDescripcion(),
                turno.getFecha(),
                turno.getHora(),
                turno.getEstadoTurno(),
                turno.getTipoTurno(),
                turno.getTipoEstudio(),
                turno.getDuracionTurno(),
                turno.getPaciente() != null ? turno.getPaciente().getId() : null,
                turno.getMedico() != null ? turno.getMedico().getId() : null,
                turno.getCentroMedico() != null ? turno.getCentroMedico().getId() : null,
                turno.getPago() != null ? turno.getPago().getId() : null
        );
    }

    /**
     * Mapea solo los atributos escalares. Las relaciones las resuelve el service por id.
     */
    public Turno toEntity(TurnoDTO dto) {
        if (dto == null) {
            return null;
        }
        Turno turno = new Turno();
        copiarDatos(turno, dto);
        return turno;
    }

    public void copiarDatos(Turno turno, TurnoDTO dto) {
        turno.setDescripcion(dto.getDescripcion());
        turno.setFecha(dto.getFecha());
        turno.setHora(dto.getHora());
        turno.setEstadoTurno(dto.getEstadoTurno());
        turno.setTipoTurno(dto.getTipoTurno());
        turno.setTipoEstudio(dto.getTipoEstudio());
        turno.setDuracionTurno(dto.getDuracionTurno());
    }
}
