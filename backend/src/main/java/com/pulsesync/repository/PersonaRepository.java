package com.pulsesync.repository;

import java.util.List;
import java.util.Optional;

import com.pulsesync.entity.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos sobre la clase base {@link Persona}. Útil cuando se necesita
 * buscar una persona sin distinguir si es médico o paciente, por ejemplo al
 * resolver datos desde el email del usuario o por DNI.
 */
@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    // Método para buscar personas por el email (solo lectura).
    Optional<Persona> findByUsuarioEmail(String email);

    // Método para buscar personas por el DNI (solo lectura).
    Optional<Persona> findByDni(String dni);

    // Método para buscar personas por el nombre (solo lectura).
    List<Persona> findByNombreContainingIgnoreCase(String nombre);
}
