package com.pulsesync.entity;

import com.pulsesync.enums.Rol;
import jakarta.persistence.*;
import lombok.*;

/**
 * Cuenta con la que una persona se autentica en PulseSync. Guarda el email
 * (único, usado como "username"), la contraseña hasheada con BCrypt y el rol
 * que determina sus permisos en la API.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;
}
