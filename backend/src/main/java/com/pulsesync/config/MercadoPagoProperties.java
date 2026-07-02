package com.pulsesync.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Getter;
import lombok.Setter;

/**
 * Propiedades de configuración de Mercado Pago (prefijo
 * {@code pulsesync.mercadopago}): access token de la cuenta, URL a la que la
 * pasarela notifica los pagos y URL base del frontend para las redirecciones
 * de vuelta tras el checkout.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "pulsesync.mercadopago")
public class MercadoPagoProperties {

    private String accessToken = "";
    private String notificationUrl = "";
    private String backUrlBase = "http://localhost:5173";
}