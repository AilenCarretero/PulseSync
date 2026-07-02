package com.pulsesync.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Getter;
import lombok.Setter;

/**
 * Propiedades de configuración de la integración con n8n (prefijo
 * {@code pulsesync.n8n}): si está habilitada, la URL del webhook al que se
 * envían los eventos y el secreto compartido para firmarlos.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "pulsesync.n8n") 
public class N8NProperties {

    private boolean enabled = false;
    private String webhookUrl;
    private String secret;
}