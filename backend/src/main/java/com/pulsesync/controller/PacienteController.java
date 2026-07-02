package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.PacienteDTO;
import com.pulsesync.service.PacienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST del ABM de pacientes. Las consultas y ediciones aplican
 * control de acceso: el personal clínico ve a cualquier paciente y cada
 * paciente puede ver y editar sus propios datos.
 */
@RestController
@RequestMapping("/api/v1/pacientes")
@RequiredArgsConstructor
public class PacienteController {

    private final PacienteService pacienteService;

    @PostMapping
    public ResponseEntity<PacienteDTO> crear(@Valid @RequestBody PacienteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pacienteService.crear(dto));
    }

    // El médico y el admin pueden ver a cualquier paciente.
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioPaciente(#id)")
    @GetMapping("/{id}")
    public ResponseEntity<PacienteDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pacienteService.buscarPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<PacienteDTO>> listar() {
        return ResponseEntity.ok(pacienteService.listar());
    }

    // Tanto el médico y el admin, como el propio paciente pueden editar los datos personales del paciente.
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO') or @authz.esPropietarioPaciente(#id)")
    @PutMapping("/{id}")
    public ResponseEntity<PacienteDTO> actualizar(@PathVariable Long id, @Valid @RequestBody PacienteDTO dto) {
        return ResponseEntity.ok(pacienteService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pacienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
