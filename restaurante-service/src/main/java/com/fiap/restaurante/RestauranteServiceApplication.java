package com.fiap.restaurante;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main entry point for the Restaurante Service microservice.
 *
 * @author Danilo Fernando
 */
@SpringBootApplication
@EnableJpaAuditing
public class RestauranteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestauranteServiceApplication.class, args);
    }
}
