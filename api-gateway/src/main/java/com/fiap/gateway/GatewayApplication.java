package com.fiap.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the API Gateway microservice.
 * <p>
 * Uses Spring Cloud Gateway (reactive / WebFlux) to route
 * requests to the downstream microservices.
 *
 * @author Danilo Fernando
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
