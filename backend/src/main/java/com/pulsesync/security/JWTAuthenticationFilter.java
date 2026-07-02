package com.pulsesync.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtro que se ejecuta UNA VEZ por request: si viene un header
 * "Authorization: Bearer &lt;token&gt;" con un access token válido, autentica al
 * usuario en el SecurityContext para que las reglas de autorización lo reconozcan.
 *
 * Si no hay token o es inválido, deja pasar la request sin autenticar (será el
 * filtro de autorización el que decida si el endpoint requiere o no sesión).
 */
@Component
@RequiredArgsConstructor
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final JWTService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader(HEADER);
        if (header == null || !header.startsWith(PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(PREFIX.length());

        try {
            // Solo aceptamos ACCESS tokens para autenticar peticiones a la API.
            if (jwtService.esValido(token, JWTService.TYPE_ACCESS)
                    && SecurityContextHolder.getContext().getAuthentication() == null) {

                String email = jwtService.extraerEmail(token);
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch (Exception e) {
            // Ante cualquier problema (usuario borrado, token raro) no autenticamos:
            // la request sigue como anónima y la autorización decidirá.
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
