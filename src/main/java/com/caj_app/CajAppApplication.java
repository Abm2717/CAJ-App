package com.caj_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación Spring Boot del cajero.
 */
@SpringBootApplication
public class CajAppApplication {

	/**
	 * Arranca la aplicación.
	 *
	 * @param args argumentos de la línea de comandos
	 */
	public static void main(String[] args) {
		SpringApplication.run(CajAppApplication.class, args);
	}

}
