package com.pulsesync.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import com.pulsesync.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Servicio encargado de EMITIR y VALIDAR los JSON Web Tokens (JWT).
 *
 * Se generan dos tipos de token:
 *   - ACCESS  : de vida corta, viaja en cada request (header Authorization: Bearer ...).
 *   - REFRESH : de vida larga, sirve para pedir un nuevo access token sin volver a loguear.
 *
 * Ambos van firmados con HMAC-SHA usando una clave secreta (jwt.secret). El tipo se
 * guarda en el claim "type" para no aceptar un refresh token donde se espera un access.
 */
@Service
public class JWTService {

    public static final String CLAIM_ROL = "rol";
    public static final String CLAIM_UID = "uid";
    public static final String CLAIM_TYPE = "type";
    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";
    public static final String TYPE_RESET = "reset";

    private final SecretKey signingKey;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;
    private final long resetExpirationMs;

    public JWTService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiration-ms}") long accessExpirationMs,
            @Value("${jwt.refresh-expiration-ms}") long refreshExpirationMs,
            @Value("${jwt.reset-expiration-ms:900000}") long resetExpirationMs) {
        // La clave debe tener al menos 256 bits (32 bytes) para HS256.
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
        this.resetExpirationMs = resetExpirationMs;
    }

    // ---------------- Emisión ----------------

    public String generarAccessToken(Usuario usuario) {
        return construir(usuario, TYPE_ACCESS, accessExpirationMs);
    }

    public String generarRefreshToken(Usuario usuario) {
        return construir(usuario, TYPE_REFRESH, refreshExpirationMs);
    }

    // Token de un solo propósito para restablecer la contraseña. Vida corta
    // (15 minutos por defecto) y tipo "reset" para que no se confunda con un
    // access/refresh válido.
    public String generarResetToken(Usuario usuario) {
        return construir(usuario, TYPE_RESET, resetExpirationMs);
    }

    private String construir(Usuario usuario, String tipo, long expiracionMs) {
        Date ahora = new Date();
        Date expira = new Date(ahora.getTime() + expiracionMs);
        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim(CLAIM_ROL, usuario.getRol().name())
                .claim(CLAIM_UID, usuario.getId())
                .claim(CLAIM_TYPE, tipo)
                .issuedAt(ahora)
                .expiration(expira)
                .signWith(signingKey)
                .compact();
    }

    // ---------------- Lectura ----------------

    public String extraerEmail(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    public String extraerTipo(String token) {
        return extraerClaim(token, c -> c.get(CLAIM_TYPE, String.class));
    }

    public <T> T extraerClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(parsear(token));
    }

    // ---------------- Validación ----------------

    /**
     * Verifica firma, expiración y que el token sea del tipo esperado
     * (TYPE_ACCESS o TYPE_REFRESH). Devuelve false ante cualquier problema.
     */
    public boolean esValido(String token, String tipoEsperado) {
        try {
            Claims claims = parsear(token);
            boolean noExpirado = claims.getExpiration().after(new Date());
            boolean tipoOk = tipoEsperado.equals(claims.get(CLAIM_TYPE, String.class));
            return noExpirado && tipoOk;
        } catch (JwtException | IllegalArgumentException e) {
            // Firma inválida, token mal formado o vencido.
            return false;
        }
    }

    private Claims parsear(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getAccessExpirationMs() {
        return accessExpirationMs;
    }

    public long getRefreshExpirationMs() {
        return refreshExpirationMs;
    }

    public long getResetExpirationMs() {
        return resetExpirationMs;
    }
}
