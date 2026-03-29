package com.parallex.storagego;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Clase principal de la aplicación StorageGo
 * Sistema CRUD para gestión de almacén de mercancías
 */
@SpringBootApplication
public class StoragegoApplication {

	public static void main(String[] args) {
		SpringApplication.run(StoragegoApplication.class, args);
	}

	/**
	 * Configuración de OpenAPI para Swagger
	 */
	@Bean
	public OpenAPI customOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("StorageGo API")
						.version("1.0.0")
						.description("API REST para gestión de almacén de mercancías con autenticación JWT, notificaciones y reportes PDF")
						.contact(new Contact()
								.name("StorageGo Support")
								.url("https://storagego.com")))
				.addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
				.components(new io.swagger.v3.oas.models.Components()
						.addSecuritySchemes("Bearer Authentication",
								new SecurityScheme()
										.type(SecurityScheme.Type.HTTP)
										.scheme("bearer")
										.bearerFormat("JWT")
										.description("JWT token obtenido al hacer login")));
	}
}
