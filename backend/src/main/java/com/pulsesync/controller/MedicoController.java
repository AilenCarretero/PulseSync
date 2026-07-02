package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.MedicoDTO;
import com.pulsesync.service.MedicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST del ABM de médicos y su búsqueda por especialidad o matrícula.
 */
@RestController
@RequestMapping("/api/v1/medicos")
@RequiredArgsConstructor
public class MedicoController {

    private final MedicoService medicoService;

    @PostMapping
    public ResponseEntity<MedicoDTO> crear(@Valid @RequestBody MedicoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicoService.crear(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(medicoService.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<MedicoDTO>> listar() {
        return ResponseEntity.ok(medicoService.listar());
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicoDTO> actualizar(@PathVariable Long id, @Valid @RequestBody MedicoDTO dto) {
        return ResponseEntity.ok(medicoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        medicoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/por-especialidad")
    public ResponseEntity<List<MedicoDTO>> buscarPorEspecialidad(@RequestParam String especializacion) {
        return ResponseEntity.ok(medicoService.buscarPorEspecialidad(especializacion));
    }

    @GetMapping("/por-matricula")
    public ResponseEntity<MedicoDTO> buscarPorMatricula(@RequestParam String matricula) {
        return ResponseEntity.ok(medicoService.buscarPorMatricula(matricula));
    }
}
