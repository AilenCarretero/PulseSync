package com.pulsesync.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Credenciales que el frontend envía al endpoint de login: email y password
 * en texto plano. Llevan validación para que ambos lleguen no vacíos y el
 * email tenga formato correcto antes de tocar la base.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    private String email;

    @NotBlank(message = "El password es obligatorio")
    private String password;
}
