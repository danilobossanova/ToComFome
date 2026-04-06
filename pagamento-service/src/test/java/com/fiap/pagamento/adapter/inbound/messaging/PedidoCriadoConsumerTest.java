package com.fiap.pagamento.adapter.inbound.messaging;

import com.fiap.pagamento.application.dto.PagamentoResponse;
import com.fiap.pagamento.application.dto.ProcessPaymentCommand;
import com.fiap.pagamento.application.port.input.ProcessPaymentPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios para o consumidor Kafka {@link PedidoCriadoConsumer}.
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class PedidoCriadoConsumerTest {

    @Mock
    private ProcessPaymentPort processPaymentPort;

    @InjectMocks
    private PedidoCriadoConsumer consumer;

    @Test
    @DisplayName("deveConsumirEProcessarEventoComSucesso")
    void deveConsumirEProcessarEventoComSucesso() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        UUID restauranteId = UUID.randomUUID();
        BigDecimal valorTotal = new BigDecimal("150.00");

        Map<String, Object> event = new HashMap<>();
        event.put("pedidoId", pedidoId.toString());
        event.put("clienteId", clienteId.toString());
        event.put("restauranteId", restauranteId.toString());
        event.put("valorTotal", valorTotal.toString());

        PagamentoResponse response = new PagamentoResponse(
                UUID.randomUUID(), pedidoId, valorTotal, "APROVADO", 1, LocalDateTime.now()
        );
        when(processPaymentPort.execute(any(ProcessPaymentCommand.class))).thenReturn(response);

        // Act
        consumer.consume(event);

        // Assert
        ArgumentCaptor<ProcessPaymentCommand> commandCaptor = ArgumentCaptor.forClass(ProcessPaymentCommand.class);
        verify(processPaymentPort).execute(commandCaptor.capture());

        ProcessPaymentCommand captured = commandCaptor.getValue();
        assertThat(captured.pedidoId()).isEqualTo(pedidoId);
        assertThat(captured.clienteId()).isEqualTo(clienteId);
        assertThat(captured.restauranteId()).isEqualTo(restauranteId);
        assertThat(captured.valorTotal()).isEqualByComparingTo(valorTotal);
    }

    @Test
    @DisplayName("deveCapturarExcecaoQuandoDadosInvalidos")
    void deveCapturarExcecaoQuandoDadosInvalidos() {
        // Arrange
        Map<String, Object> event = new HashMap<>();
        event.put("pedidoId", "invalido");

        // Act & Assert
        assertThatCode(() -> consumer.consume(event)).doesNotThrowAnyException();
        verify(processPaymentPort, never()).execute(any());
    }
}
