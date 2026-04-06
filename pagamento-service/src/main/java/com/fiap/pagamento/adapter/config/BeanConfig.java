package com.fiap.pagamento.adapter.config;

import com.fiap.pagamento.application.port.input.ProcessPaymentPort;
import com.fiap.pagamento.application.port.input.ReprocessPendingPort;
import com.fiap.pagamento.application.port.output.PagamentoRepositoryPort;
import com.fiap.pagamento.application.port.output.PaymentEventPublisherPort;
import com.fiap.pagamento.application.port.output.PaymentGatewayPort;
import com.fiap.pagamento.application.usecase.ProcessPaymentUseCase;
import com.fiap.pagamento.application.usecase.ReprocessPendingUseCase;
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
     * Cria o bean do caso de uso de processamento de pagamento.
     *
     * @param pagamentoRepository repositorio de pagamentos
     * @param paymentGateway      gateway de pagamento externo
     * @param eventPublisher      publicador de eventos
     * @return instancia do caso de uso
     */
    @Bean
    public ProcessPaymentPort processPaymentPort(PagamentoRepositoryPort pagamentoRepository,
                                                  PaymentGatewayPort paymentGateway,
                                                  PaymentEventPublisherPort eventPublisher) {
        return new ProcessPaymentUseCase(pagamentoRepository, paymentGateway, eventPublisher);
    }

    /**
     * Cria o bean do caso de uso de reprocessamento de pagamentos pendentes.
     *
     * @param pagamentoRepository repositorio de pagamentos
     * @param paymentGateway      gateway de pagamento externo
     * @param eventPublisher      publicador de eventos
     * @return instancia do caso de uso
     */
    @Bean
    public ReprocessPendingPort reprocessPendingPort(PagamentoRepositoryPort pagamentoRepository,
                                                      PaymentGatewayPort paymentGateway,
                                                      PaymentEventPublisherPort eventPublisher) {
        return new ReprocessPendingUseCase(pagamentoRepository, paymentGateway, eventPublisher);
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
