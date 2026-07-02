package com.pulsesync.controller;

import java.util.Map;

import com.pulsesync.config.N8NProperties;
import com.pulsesync.service.AutomatizacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Endpoints que n8n invoca para disparar las tareas programadas: envío de
 * recordatorios, marcado de ausentes y liberación de turnos no confirmados.
 * Cada llamada se autentica con el header {@code X-Webhook-Token}.
 */
@RestController
@RequestMapping("/api/v1/automatizaciones")
@RequiredArgsConstructor
public class AutomatizacionController {

    private final AutomatizacionService automatizacionService;
    private final N8NProperties n8nProperties;

    @PostMapping("/recordatorios")
    public ResponseEntity<Map<String, Object>> recordatorios(@RequestHeader(value = "X-Webhook-Token", required = false) String token) {
        validarToken(token);
        int procesados = automatizacionService.enviarRecordatorios();
        return ResponseEntity.ok(Map.of("tarea", "recordatorios", "procesados", procesados));
    }

    @PostMapping("/marcar-ausentes")
    public ResponseEntity<Map<String, Object>> marcarAusentes(@RequestHeader(value = "X-Webhook-Token", required = false) String token) {
        validarToken(token);
        int procesados = automatizacionService.marcarAusentes();
        return ResponseEntity.ok(Map.of("tarea", "marcar-ausentes", "procesados", procesados));
    }

    @PostMapping("/liberar-no-confirmados")
    public ResponseEntity<Map<String, Object>> liberarNoConfirmados(@RequestHeader(value = "X-Webhook-Token", required = false) String token) {
        validarToken(token);
        int procesados = automatizacionService.liberarNoConfirmados();
        return ResponseEntity.ok(Map.of("tarea", "liberar-no-confirmados", "procesados", procesados));
    }

    // Valida el token, si falta o no coincide lanza un 401.
    private void validarToken(String token) {
        String esperado = n8nProperties.getSecret();
        if (esperado == null || !esperado.equals(token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token de automatización inválido");
        }
    }
}
