package com.pulsesync.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Cuerpo del endpoint {@code /auth/refresh}. El frontend envía el refresh
 * token vigente para obtener un nuevo access token (y un refresh token
 * renovado) sin volver a pedir las credenciales al usuario.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRequestDTO {

    @NotBlank(message = "El refresh token es obligatorio")
    private String refreshToken;
}
