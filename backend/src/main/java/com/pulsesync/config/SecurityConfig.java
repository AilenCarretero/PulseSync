package com.pulsesync.config;

import java.util.List;

import com.pulsesync.security.JWTAccessDeniedHandler;
import com.pulsesync.security.JWTAuthenticationEntryPoint;
import com.pulsesync.security.JWTAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Núcleo de la configuración de seguridad: arma la cadena de filtros HTTP, deja
 * la API sin estado (stateless) con autenticación por JWT, define qué rutas son
 * públicas y cuáles requieren autenticación, y registra el CORS, el codificador
 * de contraseñas y los handlers de acceso no autorizado y denegado.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final JWTAuthenticationFilter jwtAuthenticationFilter;
        private final JWTAuthenticationEntryPoint authenticationEntryPoint;
        private final JWTAccessDeniedHandler accessDeniedHandler;

        // Configura la cadena de filtros de seguridad, incluyendo CORS, CSRF, manejo de excepciones, reglas de autorización y el filtro JWT.
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                
                // CSRF no aplica: API stateless con tokens (no usamos cookies de sesión).
                .csrf(csrf -> csrf.disable())
                
                // Sin estado: cada request se autentica con su token, no hay HttpSession.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // Respuestas 401/403 en JSON con el formato de error de la API.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))

                // Reglas de autorización por endpoint y rol.
                .authorizeHttpRequests(auth -> auth
                        // OPTIONS: CORS preflight requests (públicas)
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        
                        // Login, refresco de token, alta pública de pacientes y flujo de recuperación de contraseña.
                        .requestMatchers(
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/register",
                                "/api/v1/auth/forgot-password",
                                "/api/v1/auth/reset-password").permitAll()

                        // Documentación OpenAPI / Swagger UI (pública)
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml").permitAll()

                        // AUTOMATIZACIONES (schedule triggers de n8n)
                        // Llamadas servidor-a-servidor: no usan JWT. La autorización la
                        // hace el propio controller validando el header X-Webhook-Token.
                        .requestMatchers("/api/v1/automatizaciones/**").permitAll()

                        // WEBHOOK de Mercado Pago: lo llama MP (sin JWT). La seguridad
                        // está en que el backend reconsulta el estado del pago a MP.
                        .requestMatchers("/api/v1/pagos/webhook/**").permitAll()

                        // WebSocket: el handshake de /ws es público (los mensajes son
                        // solo avisos de "los turnos cambiaron", sin datos sensibles).
                        .requestMatchers("/ws", "/ws/**").permitAll()

                        // USUARIOS
                        .requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")

                        // AUDITORIA
                        .requestMatchers("/api/v1/auditoria/**").hasRole("ADMIN")

                        // PERSONAS
                        .requestMatchers("/api/v1/personas/**").hasAnyRole("ADMIN", "MEDICO")

                        // CENTRO MEDICO
                        .requestMatchers(HttpMethod.GET, "/api/v1/centros-medicos/**").authenticated()
                        .requestMatchers("/api/v1/centros-medicos/**").hasRole("ADMIN")

                        // DIRECCIONES
                        .requestMatchers(HttpMethod.GET, "/api/v1/direcciones/**").authenticated()
                        .requestMatchers("/api/v1/direcciones/**").hasAnyRole("ADMIN", "MEDICO")

                        // MÉDICOS
                        .requestMatchers(HttpMethod.GET, "/api/v1/medicos/**").authenticated()
                        .requestMatchers("/api/v1/medicos/**").hasRole("ADMIN")

                        // DISPONIBILIDAD
                        .requestMatchers(HttpMethod.GET, "/api/v1/disponibilidades/**").authenticated()
                        .requestMatchers("/api/v1/disponibilidades/**").hasAnyRole("ADMIN", "MEDICO")

                        // PACIENTES
                        // Alta solo ADMIN (los pacientes se registran por /auth/register).
                        .requestMatchers(HttpMethod.POST, "/api/v1/pacientes").hasRole("ADMIN")
                        // Listado completo: ADMIN / MEDICO.
                        .requestMatchers(HttpMethod.GET, "/api/v1/pacientes").hasAnyRole("ADMIN", "MEDICO")
                        // Baja solo ADMIN
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/pacientes/**").hasRole("ADMIN")
                        // Ver / editar un paciente puntual: autenticado; el ownership.
                        .requestMatchers("/api/v1/pacientes/**").authenticated()

                        // TURNOS
                        // Acceso al Dashboard de turnos (estadísticas generales): solo ADMIN.
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/turnos/ausentismo",
                                "/api/v1/turnos/profesionales-demandados",
                                "/api/v1/turnos/turnos-por-dia",
                                "/api/v1/turnos/turnos-por-especialidad",
                                "/api/v1/turnos/ingresos",
                                "/api/v1/turnos/picos-horarios").hasRole("ADMIN")
                        // Recordatorios de turnos solo ADMIN y MEDICO (no los pacientes, que no deberían ver recordatorios de otros pacientes).
                        .requestMatchers(HttpMethod.GET, "/api/v1/turnos/recordatorios/**")
                                .hasAnyRole("ADMIN", "MEDICO")
                        // Listado completo de turnos: ADMIN / MEDICO.
                        .requestMatchers(HttpMethod.GET, "/api/v1/turnos").hasAnyRole("ADMIN", "MEDICO")
                        // Alta y baja administrativa de turnos: solo ADMIN.
                        .requestMatchers(HttpMethod.POST, "/api/v1/turnos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/turnos/*").hasRole("ADMIN")
                        // Edición / cambio de estado de un turno puntual: ADMIN o MEDICO.
                        .requestMatchers(HttpMethod.PUT, "/api/v1/turnos/*").hasAnyRole("ADMIN", "MEDICO")
                        // Resto de turnos (ver, agendar, cancelar): autenticado.
                        .requestMatchers("/api/v1/turnos/**").authenticated()

                        // HISTORIAS CLÍNICAS
                        // Acceso a historias clínicas: autenticado (paciente dueño de la historia, médico tratante o admin).
                        .requestMatchers("/api/v1/historias-clinicas/**").authenticated()

                        // ESTUDIOS E INFORMES
                        // Permisos para descargar archivos de estudios: autenticado (paciente dueño del estudio, médico tratante o admin).
                        .requestMatchers(HttpMethod.GET, "/api/v1/estudios/*/archivo").authenticated()
                        .requestMatchers("/api/v1/estudios/**", "/api/v1/informes/**")
                                .hasAnyRole("ADMIN", "MEDICO")

                        // NOTIFICACIONES
                        .requestMatchers("/api/v1/notificaciones/**").authenticated()
                        .anyRequest().authenticated())
                // Usamos el filtro JWT antes de la contraseña estandar.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
        }

        // Codificador de contraseñas: BCrypt (hash con salt incorporado).
        @Bean
        public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
                throws Exception {
        return config.getAuthenticationManager();
        }

        // CORS: permite que el frontend (en otro origen) consuma la API sin problemas de CORS.
        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://127.0.0.1:5173",
                "http://localhost:4173",
                "http://127.0.0.1:4173",
                "http://localhost:3000"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
        }
}
