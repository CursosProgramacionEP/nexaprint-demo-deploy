package com.nexaprint.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

	/**
	 * Inicia el servidor Spring Boot y carga la configuración de NexaPrint.
	 *
	 * @param args argumentos de inicio
	 * @author Grupo 07
	 */
	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}
