package com.fiap.pagamento.application.usecase;

import com.fiap.pagamento.application.dto.PagamentoAprovadoEvent;
import com.fiap.pagamento.application.dto.PagamentoPendenteEvent;
import com.fiap.pagamento.application.dto.PagamentoResponse;
import com.fiap.pagamento.application.dto.ProcessPaymentCommand;
import com.fiap.pagamento.application.port.output.PagamentoRepositoryPort;
import com.fiap.pagamento.application.port.output.PaymentEventPublisherPort;
import com.fiap.pagamento.application.port.output.PaymentGatewayPort;
import com.fiap.pagamento.domain.entity.Pagamento;
import com.fiap.pagamento.domain.valueobject.StatusPagamento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios para o caso de uso {@link ProcessPaymentUseCase}.
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class ProcessPaymentUseCaseTest {

    @Mock
    private PagamentoRepositoryPort pagamentoRepository;

    @Mock
    private PaymentGatewayPort paymentGateway;

    @Mock
    private PaymentEventPublisherPort eventPublisher;

    private ProcessPaymentUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ProcessPaymentUseCase(pagamentoRepository, paymentGateway, eventPublisher);
    }

    @Test
    @DisplayName("deveAprovarPagamentoQuandoGatewayRetornaSucesso")
    void deveAprovarPagamentoQuandoGatewayRetornaSucesso() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        ProcessPaymentCommand command = new ProcessPaymentCommand(
                pedidoId, UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00")
        );

        when(pagamentoRepository.findByPedidoId(pedidoId)).thenReturn(Optional.empty());
        when(paymentGateway.processPayment(pedidoId, command.valorTotal())).thenReturn(true);
        when(pagamentoRepository.save(any(Pagamento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PagamentoResponse response = useCase.execute(command);

        // Assert
        assertThat(response.status()).isEqualTo(StatusPagamento.APROVADO.name());
        assertThat(response.pedidoId()).isEqualTo(pedidoId);

        ArgumentCaptor<PagamentoAprovadoEvent> eventCaptor = ArgumentCaptor.forClass(PagamentoAprovadoEvent.class);
        verify(eventPublisher).publishPagamentoAprovado(eventCaptor.capture());
        assertThat(eventCaptor.getValue().pedidoId()).isEqualTo(pedidoId);

        verify(eventPublisher, never()).publishPagamentoPendente(any());
    }

    @Test
    @DisplayName("deveMarcarComoPendenteQuandoGatewayFalha")
    void deveMarcarComoPendenteQuandoGatewayFalha() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        ProcessPaymentCommand command = new ProcessPaymentCommand(
                pedidoId, UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00")
        );

        when(pagamentoRepository.findByPedidoId(pedidoId)).thenReturn(Optional.empty());
        when(paymentGateway.processPayment(pedidoId, command.valorTotal())).thenReturn(false);
        when(pagamentoRepository.save(any(Pagamento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PagamentoResponse response = useCase.execute(command);

        // Assert
        assertThat(response.status()).isEqualTo(StatusPagamento.PENDENTE.name());
        assertThat(response.pedidoId()).isEqualTo(pedidoId);

        ArgumentCaptor<PagamentoPendenteEvent> eventCaptor = ArgumentCaptor.forClass(PagamentoPendenteEvent.class);
        verify(eventPublisher).publishPagamentoPendente(eventCaptor.capture());
        assertThat(eventCaptor.getValue().pedidoId()).isEqualTo(pedidoId);

        verify(eventPublisher, never()).publishPagamentoAprovado(any());
    }

    @Test
    @DisplayName("deveRetornarPagamentoExistenteQuandoJaProcessado")
    void deveRetornarPagamentoExistenteQuandoJaProcessado() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        ProcessPaymentCommand command = new ProcessPaymentCommand(
                pedidoId, UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00")
        );

        Pagamento existente = new Pagamento(pedidoId, new BigDecimal("100.00"));
        existente.aprovar();
        when(pagamentoRepository.findByPedidoId(pedidoId)).thenReturn(Optional.of(existente));

        // Act
        PagamentoResponse response = useCase.execute(command);

        // Assert
        assertThat(response.pedidoId()).isEqualTo(pedidoId);
        assertThat(response.status()).isEqualTo(StatusPagamento.APROVADO.name());

        verify(paymentGateway, never()).processPayment(any(), any());
        verify(pagamentoRepository, never()).save(any());
        verify(eventPublisher, never()).publishPagamentoAprovado(any());
        verify(eventPublisher, never()).publishPagamentoPendente(any());
    }
}
