package com.pulsesync.repository;

import com.pulsesync.entity.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Notificacion}. Por ahora alcanza con el CRUD
 * estándar; el listado por usuario se resuelve desde el service.
 */
@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
}
