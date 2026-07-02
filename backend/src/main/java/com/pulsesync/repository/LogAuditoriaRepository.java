package com.pulsesync.repository;

import java.util.List;

import com.pulsesync.entity.LogAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link LogAuditoria}. Devuelve los registros ordenados
 * del más reciente al más antiguo para que el ADMIN consulte qué acciones
 * sensibles se ejecutaron y cuándo.
 */
@Repository
public interface LogAuditoriaRepository extends JpaRepository<LogAuditoria, Long> {

    // Para que el ADMIN vea los accesos más recientes primero.
    List<LogAuditoria> findAllByOrderByTimestampDesc();
}
