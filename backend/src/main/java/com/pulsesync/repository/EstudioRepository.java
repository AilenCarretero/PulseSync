package com.pulsesync.repository;

import java.util.List;

import com.pulsesync.entity.Estudio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Estudio}. Permite listar los estudios ordenados
 * por fecha descendente, como se muestran en la línea de tiempo de la
 * historia clínica.
 */
@Repository
public interface EstudioRepository extends JpaRepository<Estudio, Long> {

    // Método para listar los estudios desde el más reciente al más antiguo.
    List<Estudio> findAllByOrderByFechaEstudioDesc();
}
