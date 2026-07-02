package com.pulsesync.controller;

import java.time.LocalDate;
import java.util.List;

import com.pulsesync.dto.DisponibilidadDTO;
import com.pulsesync.dto.SlotDisponibleDTO;
import com.pulsesync.enums.DiaSemana;
import com.pulsesync.service.DisponibilidadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST de la agenda semanal del médico: ABM de franjas de
 * disponibilidad, validación de qué días atiende y cálculo de los horarios
 * libres (slots) que consume el flujo de reserva del paciente.
 */
@RestController
@RequestMapping("/api/v1/disponibilidades")
@RequiredArgsConstructor
public class DisponibilidadController {

    private final DisponibilidadService disponibilidadService;

    @PostMapping("/medico/{medicoId}")
    public ResponseEntity<DisponibilidadDTO> crearParaMedico(@PathVariable Long medicoId, @Valid @RequestBody DisponibilidadDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(disponibilidadService.crearParaMedico(medicoId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DisponibilidadDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(disponibilidadService.buscarPorId(id));
    }

    @GetMapping("/medico/{medicoId}")
    public ResponseEntity<List<DisponibilidadDTO>> listarPorMedico(@PathVariable Long medicoId) {
        return ResponseEntity.ok(disponibilidadService.listarPorMedico(medicoId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DisponibilidadDTO> actualizar(@PathVariable Long id, @Valid @RequestBody DisponibilidadDTO dto) {
        return ResponseEntity.ok(disponibilidadService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        disponibilidadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Método que valida si el médico atiende un día de la semana en concreto.
    @GetMapping("/validar")
    public ResponseEntity<Boolean> medicoAtiendeElDia(@RequestParam Long medicoId, @RequestParam DiaSemana diaSemana) {
        return ResponseEntity.ok(disponibilidadService.medicoAtiendeElDia(medicoId, diaSemana));
    }

    // Horarios libres de un médico entre dos fechas (para el flujo de reserva del paciente).
    @GetMapping("/medico/{medicoId}/slots")
    public ResponseEntity<List<SlotDisponibleDTO>> slotsDisponibles(
            @PathVariable Long medicoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(disponibilidadService.obtenerSlotsDisponibles(medicoId, desde, hasta));
    }
}
