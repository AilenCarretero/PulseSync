package com.pulsesync;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación PulseSync.
 * <p>
 * Inicia el contexto de Spring Boot, levanta el servidor embebido (Tomcat) y
 * dispara el autoescaneo del paquete {@code com.pulsesync}, registrando
 * controllers, services, repositorios y demás componentes anotados.
 */
@SpringBootApplication
public class PulsesyncApplication {

	public static void main(String[] args) {
		SpringApplication.run(PulsesyncApplication.class, args);
	}

}
