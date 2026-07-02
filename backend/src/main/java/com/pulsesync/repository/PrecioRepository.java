package com.pulsesync.repository;

import java.util.Optional;

import com.pulsesync.entity.Precio;
import com.pulsesync.enums.TipoTurno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Precio}. Hay una fila por tipo de turno, así que la
 * búsqueda principal es por {@link TipoTurno}.
 */
@Repository
public interface PrecioRepository extends JpaRepository<Precio, Long> {

    Optional<Precio> findByTipoTurno(TipoTurno tipoTurno);
}
