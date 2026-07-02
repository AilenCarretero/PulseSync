package com.pulsesync.repository;

import java.util.Optional;

import com.pulsesync.entity.PrecioEstudio;
import com.pulsesync.enums.TipoEstudio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link PrecioEstudio}. Una fila por tipo de estudio.
 */
@Repository
public interface PrecioEstudioRepository extends JpaRepository<PrecioEstudio, Long> {

    Optional<PrecioEstudio> findByTipoEstudio(TipoEstudio tipoEstudio);
}
