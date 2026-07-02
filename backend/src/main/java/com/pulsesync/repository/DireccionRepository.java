package com.pulsesync.repository;

import com.pulsesync.entity.Direccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Direccion}. Hereda el CRUD estándar de Spring Data
 * JPA; no necesita queries propias.
 */
@Repository
public interface DireccionRepository extends JpaRepository<Direccion, Long> {
}
