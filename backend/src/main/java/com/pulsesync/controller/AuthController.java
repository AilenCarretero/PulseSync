package com.pulsesync.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.pulsesync.dto.HistoriaClinicaDTO;
import com.pulsesync.dto.request.ForgotPasswordRequestDTO;
import com.pulsesync.dto.request.LoginRequestDTO;
import com.pulsesync.dto.response.LoginResponseDTO;
import com.pulsesync.dto.PacienteDTO;
import com.pulsesync.dto.request.RefreshTokenRequestDTO;
import com.pulsesync.dto.request.RegisterRequestDTO;
import com.pulsesync.dto.request.ResetPasswordRequestDTO;
import com.pulsesync.dto.response.TokenResponseDTO;
import com.pulsesync.dto.UsuarioDTO;
import com.pulsesync.exception.ErrorResponse;
import com.pulsesync.enums.Rol;
import com.pulsesync.entity.Usuario;
import com.pulsesync.repository.MedicoRepository;
import com.pulsesync.repository.PacienteRepository;
import com.pulsesync.repository.UsuarioRepository;
import com.pulsesync.security.JWTService;
import com.pulsesync.security.UsuarioDetails;
import com.pulsesync.service.HistoriaClinicaService;
import com.pulsesync.service.PacienteService;
import com.pulsesync.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints de autenticación: login, registro público de pacientes, renovación
 * de tokens (refresh) y el flujo de recuperación de contraseña (solicitud y
 * reseteo). Emite los JWT que el resto de la API usa para autorizar.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private static final String TOKEN_TYPE = "Bearer";

    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final UsuarioService usuarioService;
    private final PacienteService pacienteService;
    private final HistoriaClinicaService historiaClinicaService;
    private final PasswordEncoder passwordEncoder;

    // Validación de credenciales y emisión de tokens.
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO credenciales) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    credenciales.getEmail(), credenciales.getPassword()));
        } catch (AuthenticationException e) {
            return error401("Email o contraseña incorrectos");
        }

        Usuario usuario = usuarioRepository.findByEmail(credenciales.getEmail()).orElseThrow();
        LoginResponseDTO respuesta = armarRespuesta(usuario);
        agregarTokens(respuesta, usuario);
        return ResponseEntity.ok(respuesta);
    }

    // Registro público de un PACIENTE.
    @PostMapping("/register")
    @Transactional
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequestDTO datos) {

        // 1) Usuario con rol PACIENTE forzado (nunca se puede crear ADMIN/MEDICO por acá).
        UsuarioDTO usuarioDTO = new UsuarioDTO();
        usuarioDTO.setEmail(datos.getEmail().trim());
        usuarioDTO.setPassword(datos.getPassword());
        usuarioDTO.setRol(Rol.PACIENTE);
        Long usuarioId = usuarioService.crear(usuarioDTO).getId();

        // 2) Paciente vinculado al usuario.
        PacienteDTO pacienteDTO = new PacienteDTO();
        pacienteDTO.setNombre(datos.getNombre().trim());
        pacienteDTO.setApellido(datos.getApellido().trim());
        pacienteDTO.setDni(datos.getDni().trim());
        pacienteDTO.setGenero(datos.getGenero());
        pacienteDTO.setFechaNacimiento(datos.getFechaNacimiento());
        pacienteDTO.setTelefono(datos.getTelefono());
        pacienteDTO.setUsuarioId(usuarioId);
        Long pacienteId = pacienteService.crear(pacienteDTO).getId();

        // 3) Historia clínica vacía para que el portal funcione de inmediato.
        HistoriaClinicaDTO historia = new HistoriaClinicaDTO();
        historia.setFechaCreacion(LocalDate.now());
        historia.setObservacionGeneral("Alta de paciente desde el portal web.");
        historiaClinicaService.crearParaPaciente(pacienteId, historia);

        // 4) Auto-login: devolvemos datos + tokens.
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        LoginResponseDTO respuesta = armarRespuesta(usuario);
        agregarTokens(respuesta, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // ---------------- Refresh ----------------

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshTokenRequestDTO datos) {
        String refreshToken = datos.getRefreshToken();

        if (!jwtService.esValido(refreshToken, JWTService.TYPE_REFRESH)) {
            return error401("Refresh token inválido o expirado. Iniciá sesión nuevamente.");
        }

        String email = jwtService.extraerEmail(refreshToken);
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) {
            return error401("El usuario del token ya no existe.");
        }

        // Rotamos ambos tokens: nuevo access + nuevo refresh.
        TokenResponseDTO respuesta = new TokenResponseDTO(
                jwtService.generarAccessToken(usuario),
                jwtService.generarRefreshToken(usuario),
                TOKEN_TYPE);
        return ResponseEntity.ok(respuesta);
    }

    // ---------------- Recuperar contraseña ----------------

    /**
     * Solicita un enlace para restablecer la contraseña.
     *
     * Por seguridad responde SIEMPRE 204 (No Content), exista o no el email,
     * para no filtrar qué correos están registrados. Si el usuario existe,
     * generamos un token JWT de tipo "reset" con vida corta (15 min).
     *
     * NOTA: en esta etapa no hay servicio de email configurado, así que el
     * token se imprime en el log del servidor. Cuando se integre el envío
     * real, basta con disparar el correo desde acá con el enlace
     * "<frontend>/restablecer-contrasena?token=<resetToken>".
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO datos) {
        String email = datos.getEmail().trim();
        usuarioRepository.findByEmail(email).ifPresent(usuario -> {
            String resetToken = jwtService.generarResetToken(usuario);
            // TODO: enviar este token por email cuando esté disponible el servicio.
            log.info("[forgot-password] Token de restablecimiento para {} (válido {} ms): {}",
                    email, jwtService.getResetExpirationMs(), resetToken);
        });
        return ResponseEntity.noContent().build();
    }

    /**
     * Restablece la contraseña a partir del token enviado por email.
     * Valida que el token sea de tipo "reset" y no esté expirado.
     */
    @PostMapping("/reset-password")
    @Transactional
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO datos) {
        String token = datos.getToken();

        if (!jwtService.esValido(token, JWTService.TYPE_RESET)) {
            return error400("El enlace de restablecimiento es inválido o expiró. Solicitá uno nuevo.");
        }

        String email = jwtService.extraerEmail(token);
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) {
            return error400("El enlace de restablecimiento ya no es válido. Solicitá uno nuevo.");
        }

        // Hasheamos siempre con BCrypt antes de persistir.
        usuario.setPassword(passwordEncoder.encode(datos.getPassword()));
        usuarioRepository.save(usuario);
        return ResponseEntity.noContent().build();
    }

    // ---------------- Usuario actual ----------------

    @GetMapping("/me")
    public ResponseEntity<LoginResponseDTO> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UsuarioDetails details = (UsuarioDetails) authentication.getPrincipal();
        return ResponseEntity.ok(armarRespuesta(details.getUsuario()));
    }

    // ---------------- Helpers ----------------

    /**
     * Arma la respuesta con los datos del usuario y, según el rol, el id de la
     * entidad de dominio asociada (Paciente o Medico) que el frontend usa para
     * decidir qué portal mostrar. NO incluye tokens.
     */
    private LoginResponseDTO armarRespuesta(Usuario usuario) {
        LoginResponseDTO respuesta = new LoginResponseDTO();
        respuesta.setUsuarioId(usuario.getId());
        respuesta.setEmail(usuario.getEmail());
        respuesta.setRol(usuario.getRol());

        if (usuario.getRol() == Rol.PACIENTE) {
            pacienteRepository.findByUsuarioId(usuario.getId()).ifPresent(p -> {
                respuesta.setPacienteId(p.getId());
                respuesta.setNombre(p.getNombre());
                respuesta.setApellido(p.getApellido());
            });
        } else if (usuario.getRol() == Rol.MEDICO) {
            medicoRepository.findByUsuarioId(usuario.getId()).ifPresent(m -> {
                respuesta.setMedicoId(m.getId());
                respuesta.setNombre(m.getNombre());
                respuesta.setApellido(m.getApellido());
            });
        }
        return respuesta;
    }

    private void agregarTokens(LoginResponseDTO respuesta, Usuario usuario) {
        respuesta.setAccessToken(jwtService.generarAccessToken(usuario));
        respuesta.setRefreshToken(jwtService.generarRefreshToken(usuario));
        respuesta.setTokenType(TOKEN_TYPE);
    }

    private ResponseEntity<ErrorResponse> error401(String mensaje) {
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                mensaje,
                null);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    private ResponseEntity<ErrorResponse> error400(String mensaje) {
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                mensaje,
                null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
