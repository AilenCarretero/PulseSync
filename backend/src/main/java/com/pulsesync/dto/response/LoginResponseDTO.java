package com.pulsesync.dto.response;

import com.pulsesync.enums.Rol;
import lombok.*;

/**
 * Respuesta devuelta al frontend tras un login exitoso.
 * <p>
 * Incluye los datos de identidad necesarios para que la UI sepa qué mostrar
 * (rol, nombre, id del paciente o médico asociado) y el par de tokens JWT
 * (access + refresh) con los que se autenticarán los siguientes pedidos.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    private Long usuarioId;
    private String email;
    private Rol rol;
    private String nombre;
    private String apellido;
    private Long pacienteId;
    private Long medicoId;

    // Tokens JWT
    private String accessToken;
    private String refreshToken;
    private String tokenType;
}
