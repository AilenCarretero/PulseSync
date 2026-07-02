package com.pulsesync.config;

import java.time.Duration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.client.RestClient;

/**
 * Infraestructura para comunicarse con n8n: registra el {@link RestClient}
 * (con timeouts de conexión y lectura acotados) usado para invocar los webhooks
 * y habilita la ejecución asíncrona de esos envíos.
 */
@Configuration
@EnableAsync
@EnableConfigurationProperties(N8NProperties.class)
public class N8NConfig {

    @Bean
    public RestClient n8nRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(30));
        return RestClient.builder().requestFactory(factory).build();
    }
}