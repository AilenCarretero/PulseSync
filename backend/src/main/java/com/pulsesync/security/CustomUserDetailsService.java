package com.pulsesync.security;

import com.pulsesync.entity.Usuario;
import com.pulsesync.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Le dice a Spring Security cómo cargar un usuario a partir de su "username",
 * que en PulseSync es el email. Lo usa tanto el AuthenticationManager (en el login)
 * como el filtro JWT (en cada request autenticada).
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No existe un usuario con el email " + email));
        return new UsuarioDetails(usuario);
    }
}
