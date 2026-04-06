package com.fiap.pedido.adapter.config;

import com.fiap.pedido.application.port.input.ConfirmPedidoPort;
import com.fiap.pedido.application.port.input.CreatePedidoPort;
import com.fiap.pedido.application.port.input.FindPedidoPort;
import com.fiap.pedido.application.port.input.UpdatePedidoStatusPort;
import com.fiap.pedido.application.port.output.CardapioValidatorPort;
import com.fiap.pedido.application.port.output.PedidoEventPublisherPort;
import com.fiap.pedido.application.port.output.PedidoRepositoryPort;
import com.fiap.pedido.application.usecase.ConfirmPedidoUseCase;
import com.fiap.pedido.application.usecase.CreatePedidoUseCase;
import com.fiap.pedido.application.usecase.FindPedidoUseCase;
import com.fiap.pedido.application.usecase.UpdatePedidoStatusUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuracao de beans para injecao de dependencia dos casos de uso.
 *
 * <p>Registra os use cases como beans Spring, conectando as portas
 * de entrada aos adaptadores de saida.</p>
 *
 * @author Danilo Fernando
 */
@Configuration
public class BeanConfig {

    /**
     * Cria o bean do caso de uso de criacao de pedidos.
     *
     * @param pedidoRepository  porta de repositorio de pedidos
     * @param cardapioValidator porta de validacao de cardapio
     * @return instancia do caso de uso
     */
    @Bean
    public CreatePedidoPort createPedidoPort(PedidoRepositoryPort pedidoRepository,
                                              CardapioValidatorPort cardapioValidator) {
        return new CreatePedidoUseCase(pedidoRepository, cardapioValidator);
    }

    /**
     * Cria o bean do caso de uso de confirmacao de pedidos.
     *
     * @param pedidoRepository porta de repositorio de pedidos
     * @param eventPublisher   porta de publicacao de eventos
     * @return instancia do caso de uso
     */
    @Bean
    public ConfirmPedidoPort confirmPedidoPort(PedidoRepositoryPort pedidoRepository,
                                                PedidoEventPublisherPort eventPublisher) {
        return new ConfirmPedidoUseCase(pedidoRepository, eventPublisher);
    }

    /**
     * Cria o bean do caso de uso de consulta de pedidos.
     *
     * @param pedidoRepository porta de repositorio de pedidos
     * @return instancia do caso de uso
     */
    @Bean
    public FindPedidoPort findPedidoPort(PedidoRepositoryPort pedidoRepository) {
        return new FindPedidoUseCase(pedidoRepository);
    }

    /**
     * Cria o bean do caso de uso de atualizacao de status.
     *
     * @param pedidoRepository porta de repositorio de pedidos
     * @return instancia do caso de uso
     */
    @Bean
    public UpdatePedidoStatusPort updatePedidoStatusPort(PedidoRepositoryPort pedidoRepository) {
        return new UpdatePedidoStatusUseCase(pedidoRepository);
    }

    /**
     * Cria o bean do RestTemplate para chamadas HTTP entre servicos.
     *
     * @return instancia do RestTemplate
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
