package com.pulsesync.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configura la documentación OpenAPI / Swagger UI de la API y registra el
 * esquema de seguridad JWT (Bearer) para poder probar los endpoints protegidos
 * desde {@code /swagger-ui.html}.
 */
@Configuration
public class OpenAPIConfig {

        private static final String ESQUEMA_JWT = "bearerAuth";

        /**
         * Construye el bean OpenAPI con los metadatos de la API y aplica el
         * esquema JWT por defecto a todos los endpoints documentados.
         */
        @Bean
        public OpenAPI pulseSyncOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("PulseSync API")
                        .description("API de gestión de turnos cardiológicos — Proyecto Integrador UTN FRM")
                        .version("v1"))

                // Aplica el esquema JWT por defecto a todos los endpoints documentados.
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT,
                        new SecurityScheme()
                                .name(ESQUEMA_JWT)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Pegá el access token (sin el prefijo 'Bearer ').")));
        }
}
