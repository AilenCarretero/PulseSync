package com.pulsesync.controller;

import java.util.List;

import com.pulsesync.dto.PersonaDTO;
import com.pulsesync.service.PersonaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints REST de búsqueda de personas (médicos o pacientes) por email, DNI
 * o nombre.
 */
@RestController
@RequestMapping("/api/v1/personas")
@RequiredArgsConstructor
public class PersonaController {

    private final PersonaService personaService;

    @GetMapping("/por-email")
    public ResponseEntity<PersonaDTO> buscarPorEmail(@RequestParam String email) {
        return ResponseEntity.ok(personaService.buscarPorEmail(email));
    }

    @GetMapping("/por-dni")
    public ResponseEntity<PersonaDTO> buscarPorDni(@RequestParam String dni) {
        return ResponseEntity.ok(personaService.buscarPorDni(dni));
    }

    @GetMapping("/por-nombre")
    public ResponseEntity<List<PersonaDTO>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(personaService.buscarPorNombre(nombre));
    }
}
