package com.pulsesync.repository;

import com.pulsesync.enums.DiaSemana;
import com.pulsesync.entity.Disponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Disponibilidad}. Además del CRUD provee una
 * consulta para verificar si un médico tiene franja activa en un día puntual
 * de la semana, validación previa al alta de un turno.
 */
@Repository
public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Long> {

    // Método para validar si un médico atiende en un día de la semana en concreto.
    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Medico m JOIN m.disponibilidades d WHERE m.id = :medicoId AND d.diaSemana = :diaSemana AND d.activo = true")
    boolean existeDisponibilidadActiva(@Param("medicoId") Long medicoId,
                                       @Param("diaSemana") DiaSemana diaSemana);
}
