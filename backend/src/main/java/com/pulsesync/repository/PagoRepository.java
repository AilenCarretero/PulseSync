package com.pulsesync.repository;

import com.pulsesync.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Pago}. Expone únicamente el CRUD por defecto; las
 * relaciones con turnos se navegan desde {@code TurnoRepository}.
 */
@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {
}
