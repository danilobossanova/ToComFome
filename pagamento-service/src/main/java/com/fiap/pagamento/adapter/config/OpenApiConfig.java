package com.fiap.pagamento.adapter.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracao do OpenAPI/Swagger para documentacao da API do pagamento-service.
 *
 * <p>Este servico e interno e nao requer autenticacao JWT.</p>
 *
 * @author Danilo Fernando
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configura a especificacao OpenAPI com informacoes da API.
     *
     * @return configuracao OpenAPI
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Pagamento Service API")
                        .description("Microservico de processamento de pagamentos - servico interno")
                        .version("1.0.0"));
    }
}
