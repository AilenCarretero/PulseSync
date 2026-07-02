package com.pulsesync.service;

import java.util.List;

import com.pulsesync.dto.UsuarioDTO;

/**
 * Contrato del ABM de cuentas de usuario (email + password + rol). Lo usan los
 * endpoints administrativos y los flujos de login/registro.
 */
public interface UsuarioService {

    UsuarioDTO crear(UsuarioDTO dto);

    UsuarioDTO actualizar(Long id, UsuarioDTO dto);

    UsuarioDTO buscarPorId(Long id);

    List<UsuarioDTO> listar();

    void eliminar(Long id);

    // Método para buscar personas por el email.
    UsuarioDTO buscarPorEmail(String email);
}
