package com.pulsesync.mapper;

import com.pulsesync.dto.HistoriaClinicaDTO;
import com.pulsesync.entity.HistoriaClinica;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link HistoriaClinica} y {@link HistoriaClinicaDTO}. El
 * estado del soft delete ({@code activa}, {@code fechaInactivacion}) se lee
 * pero no se copia desde el DTO: lo administra el service.
 */
@Component
public class HistoriaClinicaMapper {

    public HistoriaClinicaDTO toDTO(HistoriaClinica historiaClinica) {
        if (historiaClinica == null) {
            return null;
        }
        return new HistoriaClinicaDTO(
                historiaClinica.getId(),
                historiaClinica.getFechaCreacion(),
                historiaClinica.getObservacionGeneral(),
                historiaClinica.getRutaHistoriaPDF(),
                historiaClinica.isActiva(),
                historiaClinica.getFechaInactivacion()
        );
    }

    public HistoriaClinica toEntity(HistoriaClinicaDTO dto) {
        if (dto == null) {
            return null;
        }
        HistoriaClinica historiaClinica = new HistoriaClinica();
        copiarDatos(historiaClinica, dto);
        return historiaClinica;
    }

    public void copiarDatos(HistoriaClinica historiaClinica, HistoriaClinicaDTO dto) {
        historiaClinica.setFechaCreacion(dto.getFechaCreacion());
        historiaClinica.setObservacionGeneral(dto.getObservacionGeneral());
        historiaClinica.setRutaHistoriaPDF(dto.getRutaHistoriaPDF());
        // No copiamos `activa` ni `fechaInactivacion`: son flags de ciclo de
        // vida administrados por el service (soft delete), no por el cliente.
    }
}
