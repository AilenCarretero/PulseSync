package com.pulsesync.config;

import com.mercadopago.MercadoPagoConfig;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

/**
 * Inicializa el SDK de Mercado Pago al arrancar la aplicación: si hay un access
 * token configurado, lo deja seteado de forma global para todas las llamadas a
 * la pasarela. Sin token, la integración de pagos queda inactiva.
 */
@Configuration
@RequiredArgsConstructor
public class MercadoPagoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoConfiguration.class);

    private final MercadoPagoProperties properties;

    @PostConstruct
    public void init() {
        if (properties.getAccessToken() != null && !properties.getAccessToken().isBlank()) {
            MercadoPagoConfig.setAccessToken(properties.getAccessToken());
            log.info("[MercadoPago] SDK inicializado (access token configurado).");
        } else {
            log.info("[MercadoPago] Sin access token; la integración de pagos está inactiva.");
        }
    }
}
