package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.LogAuditoriaDTO;
import com.pulsesync.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint REST de consulta de la auditoría de acciones sensibles. Reservado
 * para usuarios con rol ADMIN.
 */
@RestController
@RequestMapping("/api/v1/auditoria")
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    // Endpoint para listar los logs de auditoría recientes.
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LogAuditoriaDTO>> listar() {
        return ResponseEntity.ok(auditoriaService.listarRecientes());
    }
}
