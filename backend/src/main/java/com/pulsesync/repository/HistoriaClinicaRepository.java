package com.pulsesync.repository;

import java.util.Optional;

import com.pulsesync.entity.HistoriaClinica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link HistoriaClinica}. Como la relación con paciente es
 * unidireccional desde {@code Paciente}, este repo incluye una consulta JPQL
 * para obtener la historia a partir del id del paciente.
 */
@Repository
public interface HistoriaClinicaRepository extends JpaRepository<HistoriaClinica, Long> {

    // Método para obtener la historia clínica de un paciente.
    @Query("SELECT p.historiaClinica FROM Paciente p WHERE p.id = :pacienteId")
    Optional<HistoriaClinica> findByPacienteId(@Param("pacienteId") Long pacienteId);
}
