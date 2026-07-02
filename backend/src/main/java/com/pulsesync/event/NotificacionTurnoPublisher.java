package com.pulsesync.event;

import com.pulsesync.entity.Notificacion;
import com.pulsesync.entity.Pago;
import com.pulsesync.entity.Turno;
import com.pulsesync.enums.CanalNotificacion;
import com.pulsesync.enums.EstadoNotificacion;
import com.pulsesync.enums.TipoNotificacion;
import com.pulsesync.repository.TurnoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Centraliza el "programar una notificación para un turno": crea la
 * {@link Notificacion} en estado {@code PENDIENTE}, la persiste como parte del
 * agregado {@code Turno} y publica el {@link TurnoNotificacionEvent} para que el
 * listener avise a n8n.
 *
 * <p>Persistir la notificación ANTES de enviar cumple dos objetivos de la tesis:
 * <b>trazabilidad</b> (queda registro de cada aviso, su estado e intentos) e
 * <b>idempotencia</b> (su id viaja a n8n como clave para no duplicar envíos).</p>
 *
 * <p>Debe invocarse dentro de la transacción del service que maneja el turno: el
 * {@code saveAndFlush} asigna el id a la notificación antes de armar el evento, y
 * el evento se procesa recién {@code AFTER_COMMIT}.</p>
 */
@Component
@RequiredArgsConstructor
public class NotificacionTurnoPublisher {

    private final TurnoRepository turnoRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Programa una notificación del {@code tipo} indicado para el {@code turno}
     * (canal EMAIL por defecto) y publica el evento correspondiente. Si el turno
     * es nulo, no hace nada.
     */
    public void publicar(Turno turno, TipoNotificacion tipo) {
        if (turno == null) {
            return;
        }
        Notificacion notificacion = persistirNotificacion(turno, tipo);
        eventPublisher.publishEvent(TurnoNotificacionEvent.desde(turno, notificacion));
    }

    /**
     * Programa el comprobante de un pago acreditado: crea la notificación
     * COMPROBANTE_PAGO sobre el turno y publica el evento incluyendo los datos
     * del {@link Pago} (monto y método).
     */
    public void publicarComprobante(Turno turno, Pago pago) {
        if (turno == null) {
            return;
        }
        Notificacion notificacion = persistirNotificacion(turno, TipoNotificacion.COMPROBANTE_PAGO);
        eventPublisher.publishEvent(TurnoNotificacionEvent.desdeComprobante(turno, notificacion, pago));
    }

    /**
     * Crea una {@link Notificacion} PENDIENTE del tipo indicado, asociada al
     * turno (cascade ALL), y la persiste para que obtenga su id.
     */
    private Notificacion persistirNotificacion(Turno turno, TipoNotificacion tipo) {
        Notificacion notificacion = new Notificacion();
        notificacion.setTipoNotificacion(tipo);
        notificacion.setCanalNotificacion(CanalNotificacion.EMAIL);
        notificacion.setEstadoNotificacion(EstadoNotificacion.PENDIENTE);
        notificacion.setIntentos(0);

        turno.getNotificaciones().add(notificacion);
        turnoRepository.saveAndFlush(turno);
        return notificacion;
    }
}
