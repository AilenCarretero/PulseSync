package com.pulsesync.config;

import javax.sql.DataSource;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

/**
 * Crea al arrancar la aplicación el índice único parcial que impide reservar
 * dos turnos en el mismo cupo (médico, fecha y hora) cuando están activos. Se
 * ejecuta con la máxima prioridad para que el índice exista antes de atender
 * pedidos; si falla, registra el motivo sin frenar el arranque.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class DBIndexInitializer implements ApplicationRunner {

    private final DataSource dataSource;

    @Value("classpath:db/indice_unico_turno_slot.sql")
    private Resource indiceTurnoSlot;

    @Override
    public void run(ApplicationArguments args) {
        try {
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator(indiceTurnoSlot);
            populator.setCommentPrefix("--");
            populator.setContinueOnError(false);
            populator.execute(dataSource);
            log.info("[DbIndexInitializer] Índice único parcial de turnos verificado/creado correctamente.");
        } catch (Exception e) {
            log.error("[DbIndexInitializer] No se pudo crear el índice único de cupos de turnos. "
                    + "Es posible que existan cupos ACTIVOS duplicados en la base. Detalle: {}",
                    e.getMessage());
        }
    }
}