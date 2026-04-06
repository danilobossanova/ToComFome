package com.fiap.pagamento.adapter.outbound.http;

import com.fiap.pagamento.application.port.output.PaymentGatewayPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * Cliente HTTP para comunicacao com o servico externo de pagamento (procpag).
 *
 * <p>Utiliza Resilience4j para Circuit Breaker, Retry e Timeout.
 * Em caso de falha, o fallback retorna {@code false} indicando que o pagamento
 * nao foi processado.</p>
 *
 * @author Danilo Fernando
 */
@Component
public class ExternalPaymentClient implements PaymentGatewayPort {

    private static final Logger log = LoggerFactory.getLogger(ExternalPaymentClient.class);

    private final RestTemplate restTemplate;
    private final String paymentUrl;

    /**
     * Cria uma nova instancia do cliente de pagamento externo.
     *
     * @param restTemplate cliente HTTP
     * @param paymentUrl   URL base do servico externo de pagamento
     */
    public ExternalPaymentClient(RestTemplate restTemplate,
                                  @Value("${payment.external-url}") String paymentUrl) {
        this.restTemplate = restTemplate;
        this.paymentUrl = paymentUrl;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @CircuitBreaker(name = "paymentService", fallbackMethod = "fallbackProcessPayment")
    @Retry(name = "paymentService")
    public boolean processPayment(UUID pedidoId, BigDecimal valor) {
        log.info("Enviando pagamento ao servico externo: pedidoId={}, valor={}", pedidoId, valor);

        Map<String, Object> requestBody = Map.of(
                "pedidoId", pedidoId.toString(),
                "valor", valor
        );

        String url = paymentUrl + "/pagamentos";
        ResponseEntity<Map> response = restTemplate.postForEntity(url, requestBody, Map.class);

        if (response.getBody() == null) {
            log.warn("Resposta vazia do servico externo para pedidoId={}", pedidoId);
            return false;
        }

        String status = String.valueOf(response.getBody().get("status"));
        log.info("Resposta do servico externo: pedidoId={}, status={}", pedidoId, status);

        return "APROVADO".equalsIgnoreCase(status);
    }

    /**
     * Fallback acionado quando o Circuit Breaker, Retry ou Timeout falham.
     *
     * @param pedidoId  identificador do pedido
     * @param valor     valor do pagamento
     * @param throwable excecao que causou o fallback
     * @return false indicando que o pagamento nao foi processado
     */
    @SuppressWarnings("unused")
    private boolean fallbackProcessPayment(UUID pedidoId, BigDecimal valor, Throwable throwable) {
        log.warn("Fallback acionado para pedidoId={}: {}", pedidoId, throwable.getMessage());
        return false;
    }
}
