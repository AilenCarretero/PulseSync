package com.pulsesync.controller;

import java.math.BigDecimal;
import java.util.List;

import com.pulsesync.dto.PrecioDTO;
import com.pulsesync.dto.PrecioEstudioDTO;
import com.pulsesync.enums.TipoEstudio;
import com.pulsesync.enums.TipoTurno;
import com.pulsesync.service.PrecioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST para consultar y editar las tarifas (precio por tipo de turno
 * y por tipo de estudio). La consulta es pública; la edición queda restringida
 * al rol ADMIN.
 */
@RestController
@RequestMapping("/api/v1/precio")
@RequiredArgsConstructor
public class PrecioController {

    private final PrecioService precioService;

    @GetMapping
    public ResponseEntity<List<PrecioDTO>> listar() {
        return ResponseEntity.ok(precioService.listar());
    }

    @GetMapping("/estudios")
    public ResponseEntity<List<PrecioEstudioDTO>> listarEstudios() {
        return ResponseEntity.ok(precioService.listarEstudios());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{tipoTurno}")
    public ResponseEntity<PrecioDTO> actualizar(@PathVariable TipoTurno tipoTurno, @Valid @RequestBody PrecioDTO dto) {
        return ResponseEntity.ok(precioService.actualizarMonto(tipoTurno, dto.getMonto()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/estudios/{tipoEstudio}")
    public ResponseEntity<PrecioEstudioDTO> actualizarEstudio(@PathVariable TipoEstudio tipoEstudio, @Valid @RequestBody PrecioEstudioDTO dto) {
        return ResponseEntity.ok(precioService.actualizarMontoEstudio(tipoEstudio, dto.getMonto()));
    }

    // Precio a cobrar para una selección del wizard (consulta, o estudio puntual).
    @GetMapping("/precio")
    public ResponseEntity<BigDecimal> precio(@RequestParam TipoTurno tipoTurno, @RequestParam(required = false) TipoEstudio tipoEstudio) {
        return ResponseEntity.ok(precioService.precioPara(tipoTurno, tipoEstudio));
    }
}
