package com.pulsesync;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test de bootstrap del proyecto. Verifica que el contexto de Spring se
 * levanta correctamente — es la red de seguridad contra errores de
 * configuración (beans mal cableados, dependencias rotas, etc.).
 */
@SpringBootTest
class PulsesyncApplicationTests {

	@Test
	void contextLoads() {
	}

}
