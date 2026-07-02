package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.CentroMedicoDTO;
import com.pulsesync.service.CentroMedicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST del ABM del centro médico y de la asignación de médicos a un
 * centro.
 */
@RestController
@RequestMapping("/api/v1/centros-medicos")
@RequiredArgsConstructor
public class CentroMedicoController {

    private final CentroMedicoService centroMedicoService;

    @PostMapping
    public ResponseEntity<CentroMedicoDTO> crear(@Valid @RequestBody CentroMedicoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(centroMedicoService.crear(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CentroMedicoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(centroMedicoService.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<CentroMedicoDTO>> listar() {
        return ResponseEntity.ok(centroMedicoService.listar());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CentroMedicoDTO> actualizar(@PathVariable Long id, @Valid @RequestBody CentroMedicoDTO dto) {
        return ResponseEntity.ok(centroMedicoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        centroMedicoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Método para agregar un médico al centro médico.
    @PutMapping("/{centroMedicoId}/medicos/{medicoId}")
    public ResponseEntity<CentroMedicoDTO> asignarMedico(@PathVariable Long centroMedicoId, @PathVariable Long medicoId) {
        return ResponseEntity.ok(centroMedicoService.asignarMedico(centroMedicoId, medicoId));
    }
}
