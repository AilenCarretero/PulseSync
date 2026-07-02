package com.pulsesync.repository;

import com.pulsesync.entity.CentroMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link CentroMedico}. Hereda el CRUD estándar de Spring
 * Data JPA y se complementa con métodos del service para asignar médicos.
 */
@Repository
public interface CentroMedicoRepository extends JpaRepository<CentroMedico, Long> {
}
