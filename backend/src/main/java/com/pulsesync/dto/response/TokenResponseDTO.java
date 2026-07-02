package com.pulsesync.dto.response;

import lombok.*;

/**
 * Respuesta del endpoint {@code /auth/refresh}: entrega un nuevo par de tokens
 * (access y refresh) cuando el frontend canjea un refresh token vigente.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponseDTO {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
}
