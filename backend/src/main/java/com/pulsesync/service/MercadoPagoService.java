package com.pulsesync.service;

import java.util.List;

import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import com.pulsesync.config.MercadoPagoProperties;
import com.pulsesync.entity.Pago;
import com.pulsesync.entity.Turno;
import com.pulsesync.enums.ProveedorPago;
import com.pulsesync.enums.TipoTurno;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.repository.PagoRepository;
import com.pulsesync.repository.TurnoRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integración con Mercado Pago (Checkout Pro).
 *
 * <ul>
 *   <li>{@link #crearPreferencia(Long)}: crea la preferencia de pago de un turno
 *       y devuelve la URL de checkout a la que se redirige al paciente. Usa la
 *       {@code external_reference = id del Pago} para poder conciliar después.</li>
 *   <li>{@link #procesarNotificacion(String, String)}: lo llama el webhook. Nunca
 *       confía en el payload: vuelve a consultarle a MP el estado real del pago y,
 *       si está aprobado, acredita el {@link Pago} (que dispara el comprobante).</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class MercadoPagoService {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoService.class);

    private final MercadoPagoProperties properties;
    private final PagoRepository pagoRepository;
    private final TurnoRepository turnoRepository;
    private final PagoService pagoService;

    /**
     * Crea la preferencia de Checkout Pro para el pago indicado y devuelve la URL
     * de pago (init_point) a la que el frontend redirige al paciente.
     */
    @Transactional
    public String crearPreferencia(Long pagoId) {
        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Pago con id " + pagoId));
        Turno turno = turnoRepository.findByPagoId(pagoId).orElse(null);

        PreferenceItemRequest item = PreferenceItemRequest.builder()
                .title(tituloPara(turno))
                .quantity(1)
                .currencyId("ARS")
                .unitPrice(pago.getMonto())
                .build();

        PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                .success(properties.getBackUrlBase() + "/pago/exito")
                .failure(properties.getBackUrlBase() + "/pago/error")
                .pending(properties.getBackUrlBase() + "/pago/pendiente")
                .build();

        PreferenceRequest.PreferenceRequestBuilder request = PreferenceRequest.builder()
                .items(List.of(item))
                .externalReference(String.valueOf(pago.getId()))
                .backUrls(backUrls);

        // auto_return solo si la URL de retorno es pública (https): Mercado Pago
        // rechaza la preferencia si pedís auto_return con back_urls en localhost.
        String backUrlBase = properties.getBackUrlBase();
        if (backUrlBase != null && backUrlBase.startsWith("https://")) {
            request.autoReturn("approved");
        }

        if (properties.getNotificationUrl() != null && !properties.getNotificationUrl().isBlank()) {
            request.notificationUrl(properties.getNotificationUrl());
        }

        try {
            Preference preference = new PreferenceClient().create(request.build());
            // Dejamos registrado el proveedor y el id de preferencia para conciliar.
            pago.setProveedorPago(ProveedorPago.MERCADO_PAGO);
            pago.setIdTransaccionExterno(preference.getId());
            pagoRepository.save(pago);
            return preference.getInitPoint();
        } catch (MPApiException e) {
            // El detalle real (status + body) viene en la respuesta de la API.
            var resp = e.getApiResponse();
            String detalle = resp != null ? resp.getStatusCode() + " - " + resp.getContent() : e.getMessage();
            log.error("[MercadoPago] Error de API creando preferencia del pago {}: {}", pagoId, detalle);
            throw new IllegalStateException("No se pudo crear la preferencia de Mercado Pago", e);
        } catch (MPException e) {
            log.error("[MercadoPago] Error creando preferencia del pago {}: {}", pagoId, e.getMessage());
            throw new IllegalStateException("No se pudo crear la preferencia de Mercado Pago", e);
        }
    }

    /**
     * Procesa una notificación de Mercado Pago. Solo actúa sobre notificaciones de
     * tipo {@code payment}: consulta el pago real en MP y, si quedó aprobado,
     * acredita el {@link Pago} correspondiente (idempotente).
     */
    public void procesarNotificacion(String tipo, String paymentId) {
        if (tipo == null || !tipo.equalsIgnoreCase("payment") || paymentId == null) {
            return;
        }
        try {
            Payment payment = new PaymentClient().get(Long.parseLong(paymentId));
            String estado = payment.getStatus();
            String externalReference = payment.getExternalReference();
            log.info("[MercadoPago] Notificación: payment {} estado={} pagoId={}",
                    paymentId, estado, externalReference);

            if ("approved".equalsIgnoreCase(estado) && externalReference != null) {
                try {
                    pagoService.aprobar(Long.parseLong(externalReference));
                } catch (IllegalStateException yaAprobado) {
                    // El pago ya estaba aprobado: la notificación es idempotente.
                    log.info("[MercadoPago] El pago {} ya estaba aprobado; se ignora.", externalReference);
                }
            }
        } catch (MPApiException | MPException | NumberFormatException e) {
            log.error("[MercadoPago] Error procesando la notificación del payment {}: {}",
                    paymentId, e.getMessage());
        }
    }

    private String tituloPara(Turno turno) {
        if (turno == null) {
            return "Turno - PulseSync";
        }
        if (turno.getTipoTurno() == TipoTurno.ESTUDIO && turno.getTipoEstudio() != null) {
            return "Estudio: " + turno.getTipoEstudio();
        }
        return "Turno: " + turno.getTipoTurno();
    }
}
