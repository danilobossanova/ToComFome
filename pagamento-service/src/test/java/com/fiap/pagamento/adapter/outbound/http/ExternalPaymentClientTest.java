package com.fiap.pagamento.adapter.outbound.http;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios para o cliente HTTP externo {@link ExternalPaymentClient}.
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class ExternalPaymentClientTest {

    @Mock
    private RestTemplate restTemplate;

    private ExternalPaymentClient client;

    @BeforeEach
    void setUp() {
        client = new ExternalPaymentClient(restTemplate, "http://procpag:8089");
    }

    @Test
    @DisplayName("deveRetornarTrueQuandoPagamentoAprovado")
    void deveRetornarTrueQuandoPagamentoAprovado() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        BigDecimal valor = new BigDecimal("100.00");
        Map<String, Object> responseBody = Map.of("status", "APROVADO");

        when(restTemplate.postForEntity(
                eq("http://procpag:8089/pagamentos"),
                any(),
                eq(Map.class)
        )).thenReturn(ResponseEntity.ok(responseBody));

        // Act
        boolean resultado = client.processPayment(pedidoId, valor);

        // Assert
        assertThat(resultado).isTrue();
    }

    @Test
    @DisplayName("deveRetornarFalseQuandoRespostaVazia")
    void deveRetornarFalseQuandoRespostaVazia() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        BigDecimal valor = new BigDecimal("100.00");

        when(restTemplate.postForEntity(
                eq("http://procpag:8089/pagamentos"),
                any(),
                eq(Map.class)
        )).thenReturn(ResponseEntity.ok(null));

        // Act
        boolean resultado = client.processPayment(pedidoId, valor);

        // Assert
        assertThat(resultado).isFalse();
    }
}
