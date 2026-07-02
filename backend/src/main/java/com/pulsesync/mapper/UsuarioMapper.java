package com.pulsesync.mapper;

import com.pulsesync.dto.UsuarioDTO;
import com.pulsesync.entity.Usuario;
import org.springframework.stereotype.Component;

/**
 * Conversor entre {@link Usuario} y {@link UsuarioDTO}. Nunca devuelve el
 * password hasheado al cliente: al pasar a DTO ese campo viaja en {@code null}.
 */
@Component
public class UsuarioMapper {

    public UsuarioDTO toDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        // No exponemos el password (hash BCrypt) en las respuestas de la API.
        return new UsuarioDTO(
                usuario.getId(),
                usuario.getEmail(),
                null,
                usuario.getRol()
        );
    }

    public Usuario toEntity(UsuarioDTO dto) {
        if (dto == null) {
            return null;
        }
        Usuario usuario = new Usuario();
        copiarDatos(usuario, dto);
        return usuario;
    }

    public void copiarDatos(Usuario usuario, UsuarioDTO dto) {
        usuario.setEmail(dto.getEmail());
        usuario.setPassword(dto.getPassword());
        usuario.setRol(dto.getRol());
    }
}
