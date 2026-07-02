package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.NotificacionDTO;
import com.pulsesync.service.NotificacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST del ABM de notificaciones asociadas a un turno (creación,
 * consulta individual y por turno, edición y baja).
 */
@RestController
@RequestMapping("/api/v1/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;

    @PostMapping("/turno/{turnoId}")
    public ResponseEntity<NotificacionDTO> crearParaTurno(@PathVariable Long turnoId, @Valid @RequestBody NotificacionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notificacionService.crearParaTurno(turnoId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificacionDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(notificacionService.buscarPorId(id));
    }

    @GetMapping("/turno/{turnoId}")
    public ResponseEntity<List<NotificacionDTO>> listarPorTurno(@PathVariable Long turnoId) {
        return ResponseEntity.ok(notificacionService.listarPorTurno(turnoId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificacionDTO> actualizar(@PathVariable Long id, @Valid @RequestBody NotificacionDTO dto) {
        return ResponseEntity.ok(notificacionService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        notificacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
