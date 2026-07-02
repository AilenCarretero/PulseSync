package com.pulsesync.repository;

import java.util.Optional;

import com.pulsesync.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Paciente}. Suma búsquedas que cruzan las relaciones
 * del paciente (su usuario, su historia clínica y los estudios de esa
 * historia) usadas por las reglas de ownership de la capa de seguridad.
 */
@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    // Método para buscar el usuario del paciente (para el login).
    Optional<Paciente> findByUsuarioId(Long usuarioId);

    // Método para obtener la historia clínica del paciente.
    Optional<Paciente> findByHistoriaClinicaId(Long historiaClinicaId);

    // Método para encontrar al paciente dueño de un estudio (vía su historia clínica).
    Optional<Paciente> findByHistoriaClinica_Estudios_Id(Long estudioId);
}
