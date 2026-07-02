package com.pulsesync.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import com.pulsesync.repository.TurnoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

// Test de integración contra un PostgreSQL real (Testcontainers).
@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class TurnoAnalyticsIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private TurnoRepository turnoRepository;

    @Test
    void esquemaYConsultasAnaliticas_funcionanContraPostgresReal() {
        LocalDate desde = LocalDate.now().minusDays(30);
        LocalDate hasta = LocalDate.now().plusDays(30);

        // Con la base vacía: el ausentismo es 0% y no hay picos ni turnos en el rango.
        assertThat(turnoRepository.calcularTasaAusentismo(desde, hasta)).isEqualTo(0.0);
        assertThat(turnoRepository.contarPicosHorarios(desde, hasta)).isEmpty();
        assertThat(turnoRepository.findByFechaBetween(desde, hasta)).isEmpty();
    }
}
