package com.pulsesync.event;

import com.pulsesync.config.N8NProperties;
import com.pulsesync.service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;

/**
 * Puente entre el backend y n8n. Escucha los {@link TurnoNotificacionEvent} que
 * publica el service y, una vez confirmada la transacción, le avisa a n8n para
 * que envíe la notificación.
 *
 * <p>Dos decisiones importantes:</p>
 * <ul>
 *   <li><b>{@code AFTER_COMMIT}</b>: el listener corre SOLO si la transacción
 *       hizo commit. Así nunca le avisamos a n8n de un turno que terminó en
 *       rollback.</li>
 *   <li><b>{@code @Async}</b>: la llamada HTTP a n8n ocurre en otro hilo, por lo
 *       que la latencia (o una caída) de n8n no afecta el tiempo de respuesta del
 *       usuario que agendó o canceló el turno.</li>
 * </ul>
 *
 * <p>Si n8n falla, se registra el error pero NO se propaga: la operación de
 * negocio (agendar/cancelar) ya se completó y no debe verse afectada. La política
 * de reintentos vive en n8n.</p>
 */
@Component
@RequiredArgsConstructor
public class N8NNotificacionListener {

    private static final Logger log = LoggerFactory.getLogger(N8NNotificacionListener.class);

    private final RestClient n8nRestClient;
    private final N8NProperties n8nProperties;
    private final NotificacionService notificacionService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTurnoNotificacion(TurnoNotificacionEvent evento) {
        // Log de diagnóstico: confirma que el listener se disparó y con qué config.
        log.info("[n8n] Listener recibió evento {} (turno {}); enabled={}, url={}",
                evento.tipo(), evento.turnoId(), n8nProperties.isEnabled(), n8nProperties.getWebhookUrl());

        if (!n8nProperties.isEnabled()) {
            log.info("[n8n] Integración deshabilitada (pulsesync.n8n.enabled=false); se omite el envío.");
            return;
        }

        boolean exito = false;
        try {
            n8nRestClient.post()
                    .uri(n8nProperties.getWebhookUrl())
                    .header("X-Webhook-Token", n8nProperties.getSecret())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(evento)
                    .retrieve()
                    .toBodilessEntity();

            exito = true;
            log.info("Notificación {} enviada a n8n para el turno {}", evento.tipo(), evento.turnoId());
        } catch (Exception ex) {
            // No relanzamos: el turno ya se agendó/canceló correctamente.
            log.error("Falló el envío a n8n de la notificación {} del turno {}: {}",
                    evento.tipo(), evento.turnoId(), ex.getMessage());
        } finally {
            // Deja registro del resultado (ENVIADA/FALLIDA, fecha e intentos) en la BD.
            notificacionService.registrarResultadoEnvio(evento.notificacionId(), exito);
        }
    }
}
