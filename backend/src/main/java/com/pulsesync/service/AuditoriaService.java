package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.LogAuditoriaDTO;

/**
 * Contrato para registrar y consultar la auditoría de acciones sensibles
 * (acceso a historia clínica, descarga de estudios, etc.).
 */
public interface AuditoriaService {

    // Registra una acción sensible (no debe interrumpir la operación principal si falla).
    void registrar(String accion, String recursoTipo, Long recursoId);

    // Lista los accesos auditados, del más reciente al más antiguo (para el ADMIN).
    List<LogAuditoriaDTO> listarRecientes();
}
