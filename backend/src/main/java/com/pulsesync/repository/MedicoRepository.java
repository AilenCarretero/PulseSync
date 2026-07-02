package com.pulsesync.repository;

import java.util.List;
import java.util.Optional;

import com.pulsesync.entity.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Medico}. Suma búsquedas usadas por la UI y por el
 * login: filtrar por especialización, encontrar al médico por su matrícula o
 * por el id del usuario que tiene asociado.
 */
@Repository
public interface MedicoRepository extends JpaRepository<Medico, Long> {

    // Método para buscar médicos por su especialidad.
    List<Medico> findByEspecializacion(String especializacion);

    // Método para buscar médicos por su número de matricula.
    Optional<Medico> findByMatricula(String matricula);

    // Método para buscar el usuario del médico (para el login).
    Optional<Medico> findByUsuarioId(Long usuarioId);
}
