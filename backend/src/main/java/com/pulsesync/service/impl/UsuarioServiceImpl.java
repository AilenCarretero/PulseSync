package com.pulsesync.service.impl;

import java.util.List;

import com.pulsesync.dto.UsuarioDTO;
import com.pulsesync.exception.RecursoNoEncontradoException;
import com.pulsesync.mapper.UsuarioMapper;
import com.pulsesync.entity.Usuario;
import com.pulsesync.repository.UsuarioRepository;
import com.pulsesync.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Implementación de {@link UsuarioService}. Garantiza que la contraseña
 * nunca se persista en texto plano (la hashea con BCrypt en el alta y solo la
 * re-encripta en la edición si llegó una nueva).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UsuarioDTO crear(UsuarioDTO dto) {
        Usuario usuario = usuarioMapper.toEntity(dto);
        // Nunca guardamos la contraseña en texto plano: la encriptamos con BCrypt.
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        return usuarioMapper.toDTO(usuarioRepository.save(usuario));
    }

    @Override
    public UsuarioDTO actualizar(Long id, UsuarioDTO dto) {
        Usuario usuario = buscarEntidad(id);
        // Guardamos el hash actual antes de copiar los datos del DTO.
        String hashActual = usuario.getPassword();
        usuarioMapper.copiarDatos(usuario, dto);
        // Solo re-encriptamos si llegó una contraseña nueva; si vino vacía, conservamos la anterior.
        if (StringUtils.hasText(dto.getPassword())) {
            usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        } else {
            usuario.setPassword(hashActual);
        }
        return usuarioMapper.toDTO(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorId(Long id) {
        return usuarioMapper.toDTO(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDTO> listar() {
        return usuarioRepository.findAll().stream()
                .map(usuarioMapper::toDTO)
                .toList();
    }

    @Override
    public void eliminar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe un Usuario con id " + id);
        }
        usuarioRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un Usuario con el email " + email));
        return usuarioMapper.toDTO(usuario);
    }

    private Usuario buscarEntidad(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un Usuario con id " + id));
    }
}
