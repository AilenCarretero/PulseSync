package com.pulsesync.repository;

import java.util.Optional;

import com.pulsesync.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a datos de {@link Usuario}. La búsqueda por email es la base del
 * login y del filtro JWT: con el email del subject del token se recupera el
 * usuario y sus permisos.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Método para buscar personas por el email.
    Optional<Usuario> findByEmail(String email);
}
