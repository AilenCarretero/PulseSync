package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.InformeDTO;
import com.pulsesync.service.InformeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST de informes médicos: se crean asociados a una historia
 * clínica y se pueden consultar, editar, eliminar y listar por recencia.
 */
@RestController
@RequestMapping("/api/v1/informes")
@RequiredArgsConstructor
public class InformeController {

    private final InformeService informeService;

    // El informe se crea asociado a una historia clínica.
    @PostMapping("/historia/{historiaClinicaId}")
    public ResponseEntity<InformeDTO> crearParaHistoria(@PathVariable Long historiaClinicaId, @Valid @RequestBody InformeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(informeService.crearParaHistoria(historiaClinicaId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InformeDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(informeService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InformeDTO> actualizar(@PathVariable Long id, @Valid @RequestBody InformeDTO dto) {
        return ResponseEntity.ok(informeService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        informeService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Listado del más reciente al más antiguo
    @GetMapping("/recientes")
    public ResponseEntity<List<InformeDTO>> listarRecientes() {
        return ResponseEntity.ok(informeService.listarRecientes());
    }
}
