package com.pulsesync.controller;

import java.util.Map;

import com.pulsesync.service.MercadoPagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de la integración con Mercado Pago: genera la preferencia de pago
 * (Checkout Pro) de un turno y recibe el webhook con el que la pasarela informa
 * el resultado. El webhook siempre responde 200 para evitar reintentos.
 */
@RestController
@RequestMapping("/api/v1/pagos")
@RequiredArgsConstructor
public class MercadoPagoController {

    private final MercadoPagoService mercadoPagoService;

    @PostMapping("/{id}/mercadopago/preferencia")
    public ResponseEntity<Map<String, String>> crearPreferencia(@PathVariable Long id) {
        String initPoint = mercadoPagoService.crearPreferencia(id);
        return ResponseEntity.ok(Map.of("initPoint", initPoint));
    }

    @PostMapping("/webhook/mercadopago")
    public ResponseEntity<Void> webhook(@RequestParam Map<String, String> params, @RequestBody(required = false) Map<String, Object> body) {
        // MP manda la info por query params (?type=payment&data.id=...) y/o en el body.
        String tipo = primerNoNulo(params.get("type"), params.get("topic"));
        String paymentId = primerNoNulo(params.get("data.id"), params.get("id"));

        if (body != null) {
            if (tipo == null && body.get("type") != null) {
                tipo = String.valueOf(body.get("type"));
            }
            if (paymentId == null && body.get("data") instanceof Map<?, ?> data && data.get("id") != null) {
                paymentId = String.valueOf(data.get("id"));
            }
        }

        mercadoPagoService.procesarNotificacion(tipo, paymentId);
        // Siempre 200: si devolvemos error, MP reintenta la notificación.
        return ResponseEntity.ok().build();
    }

    private String primerNoNulo(String a, String b) {
        return a != null ? a : b;
    }
}
