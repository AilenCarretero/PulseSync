package com.pulsesync.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Domicilio físico reutilizable, tanto para personas como para centros médicos.
 * Se mantiene como entidad propia para evitar duplicar columnas y permitir que
 * varias entidades compartan la misma dirección.
 */
@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "direccion")
public class Direccion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String calle;

    private String numero;

    private String piso;

    private String departamento;

    private String localidad;

    private String provincia;

    private String pais;
}
