package com.fiap.pedido.adapter.inbound.messaging;

import com.fiap.pedido.application.port.input.UpdatePedidoStatusPort;
import com.fiap.pedido.domain.valueobject.StatusPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.verify;

/**
 * Testes unitarios para o consumidor de eventos de pagamento.
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class PagamentoEventConsumerTest {

    @Mock
    private UpdatePedidoStatusPort updatePedidoStatusPort;

    private PagamentoEventConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new PagamentoEventConsumer(updatePedidoStatusPort);
    }

    @Test
    @DisplayName("Deve atualizar pedido para PAGO quando pagamento aprovado")
    void deveAtualizarPedidoParaPagoQuandoPagamentoAprovado() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        Map<String, Object> event = Map.of("pedidoId", pedidoId.toString());

        // Act
        consumer.handlePagamentoAprovado(event);

        // Assert
        verify(updatePedidoStatusPort).execute(pedidoId, StatusPedido.PAGO.name());
    }

    @Test
    @DisplayName("Deve atualizar pedido para PENDENTE_PAGAMENTO quando pagamento pendente")
    void deveAtualizarPedidoParaPendentePagamentoQuandoPagamentoPendente() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        Map<String, Object> event = Map.of("pedidoId", pedidoId.toString());

        // Act
        consumer.handlePagamentoPendente(event);

        // Assert
        verify(updatePedidoStatusPort).execute(pedidoId, StatusPedido.PENDENTE_PAGAMENTO.name());
    }
}
