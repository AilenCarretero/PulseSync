package com.pulsesync.dto;

import com.pulsesync.enums.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * DTO de la cuenta de usuario. Se usa en las pantallas administrativas para
 * crear o actualizar accesos al sistema; el password viaja en texto plano y
 * se hashea (BCrypt) en el service antes de persistirse.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {

    private Long id;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    private String email;

    @NotBlank(message = "El password es obligatorio")
    private String password;

    @NotNull(message = "El rol es obligatorio")
    private Rol rol;
}
