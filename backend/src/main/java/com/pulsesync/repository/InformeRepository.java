package com.pulsesync.repository;

import java.util.List;

import com.pulsesync.entity.Informe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Informe}. Además del CRUD estándar permite listar
 * los informes ordenados del más nuevo al más viejo, que es como los
 * presentamos en la historia clínica.
 */
@Repository
public interface InformeRepository extends JpaRepository<Informe, Long> {

    // Método para listar los informes desde el más reciente al más antiguo.
    List<Informe> findAllByOrderByFechaEmisionDesc();
}
