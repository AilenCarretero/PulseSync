package com.pulsesync.event;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Avisa por WebSocket que la lista de turnos cambió, para que el panel del
 * administrador se actualice sin recargar la página.
 *
 * <p>El aviso se envía <b>después del commit</b> de la transacción: así, cuando el
 * cliente recibe el mensaje y vuelve a pedir la lista, ya ve los datos nuevos.</p>
 */
@Component
@RequiredArgsConstructor
public class TurnoBroadcaster {

    private final SimpMessagingTemplate messaging;

    /** Notifica a los suscriptos de {@code /topic/turnos} que hubo un cambio. */
    public void turnosCambiaron() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    enviar();
                }
            });
        } else {
            enviar();
        }
    }

    private void enviar() {
        messaging.convertAndSend("/topic/turnos",
                Map.of("tipo", "TURNO_CAMBIADO", "ts", System.currentTimeMillis()));
    }
}
