package com.pulsesync.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Cuerpo del endpoint {@code /auth/forgot-password}. El usuario indica el
 * email asociado a su cuenta y el sistema le envía un enlace con un token
 * temporal para restablecer la contraseña.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ForgotPasswordRequestDTO {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    private String email;
}
