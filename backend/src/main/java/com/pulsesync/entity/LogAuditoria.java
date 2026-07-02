package com.pulsesync.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

/**
 * Registro de auditoría de acciones sensibles (acceso a historia clínica,
 * descarga de estudios). Cumple la sección de auditoría del proyecto.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "log_auditoria")
public class LogAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String usuarioEmail;

    private String accion;       // p. ej. "DESCARGA_ESTUDIO", "ACCESO_HISTORIA_CLINICA"

    private String recursoTipo;  // p. ej. "Estudio", "HistoriaClinica"

    private Long recursoId;

    private String ipOrigen;

    private LocalDateTime timestamp;
}
