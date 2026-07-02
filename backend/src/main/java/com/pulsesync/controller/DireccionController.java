package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.DireccionDTO;
import com.pulsesync.service.DireccionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST del ABM de domicilios reutilizables (de personas o centros
 * médicos).
 */
@RestController
@RequestMapping("/api/v1/direcciones")
@RequiredArgsConstructor
public class DireccionController {

    private final DireccionService direccionService;

    @PostMapping
    public ResponseEntity<DireccionDTO> crear(@Valid @RequestBody DireccionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(direccionService.crear(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DireccionDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(direccionService.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<DireccionDTO>> listar() {
        return ResponseEntity.ok(direccionService.listar());
    }

    @PutMapping("/{id}")
    public ResponseEntity<DireccionDTO> actualizar(@PathVariable Long id, @Valid @RequestBody DireccionDTO dto) {
        return ResponseEntity.ok(direccionService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        direccionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
