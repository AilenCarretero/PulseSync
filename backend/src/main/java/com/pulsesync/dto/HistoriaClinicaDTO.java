package com.pulsesync.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * DTO de la historia clínica del paciente. Lleva la observación general, la
 * ruta al PDF resumido y los flags de <em>soft delete</em> (Ley 26.529) que
 * mantienen la historia inactiva durante 10 años antes del borrado definitivo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistoriaClinicaDTO {

    private Long id;

    @NotNull(message = "La fecha de creación es obligatoria")
    private LocalDate fechaCreacion;

    private String observacionGeneral;
    private String rutaHistoriaPDF;

    // Soft delete (Ley 26.529): la historia se conserva 10 años inactiva antes del borrado definitivo.
    private boolean activa = true;
    private LocalDate fechaInactivacion;
}
