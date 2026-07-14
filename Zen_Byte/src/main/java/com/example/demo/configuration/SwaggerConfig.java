package com.example.demo.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig {
	@Bean
	public OpenAPI customOpenAPI() {

		return new OpenAPI().info(new Info().title("Employee Management API").version("1.0")
				.description("Spring Boot CRUD APIs with Swagger")
				.contact(new Contact().name("Prajwal Gadakh").email("prajwal@example.com")));
	}

}
