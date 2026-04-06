package com.fiap.pagamento.application.usecase;

import com.fiap.pagamento.application.dto.PagamentoAprovadoEvent;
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
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios para o caso de uso {@link ReprocessPendingUseCase}.
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class ReprocessPendingUseCaseTest {

    @Mock
    private PagamentoRepositoryPort pagamentoRepository;

    @Mock
    private PaymentGatewayPort paymentGateway;

    @Mock
    private PaymentEventPublisherPort eventPublisher;

    private ReprocessPendingUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ReprocessPendingUseCase(pagamentoRepository, paymentGateway, eventPublisher);
    }

    @Test
    @DisplayName("deveAprovarPagamentoPendenteQuandoReprocessamentoComSucesso")
    void deveAprovarPagamentoPendenteQuandoReprocessamentoComSucesso() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        Pagamento pagamento = new Pagamento(pedidoId, new BigDecimal("100.00"));
        pagamento.marcarComoPendente("Falha anterior");

        when(pagamentoRepository.findByStatus(StatusPagamento.PENDENTE)).thenReturn(List.of(pagamento));
        when(paymentGateway.processPayment(pedidoId, pagamento.getValor())).thenReturn(true);
        when(pagamentoRepository.save(any(Pagamento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        useCase.execute();

        // Assert
        ArgumentCaptor<Pagamento> pagamentoCaptor = ArgumentCaptor.forClass(Pagamento.class);
        verify(pagamentoRepository).save(pagamentoCaptor.capture());
        assertThat(pagamentoCaptor.getValue().isAprovado()).isTrue();

        ArgumentCaptor<PagamentoAprovadoEvent> eventCaptor = ArgumentCaptor.forClass(PagamentoAprovadoEvent.class);
        verify(eventPublisher).publishPagamentoAprovado(eventCaptor.capture());
        assertThat(eventCaptor.getValue().pedidoId()).isEqualTo(pedidoId);
    }

    @Test
    @DisplayName("deveManterPendenteQuandoReprocessamentoFalha")
    void deveManterPendenteQuandoReprocessamentoFalha() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        Pagamento pagamento = new Pagamento(pedidoId, new BigDecimal("100.00"));
        pagamento.marcarComoPendente("Falha anterior");
        int tentativasAntes = pagamento.getTentativas();

        when(pagamentoRepository.findByStatus(StatusPagamento.PENDENTE)).thenReturn(List.of(pagamento));
        when(paymentGateway.processPayment(pedidoId, pagamento.getValor())).thenReturn(false);
        when(pagamentoRepository.save(any(Pagamento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        useCase.execute();

        // Assert
        ArgumentCaptor<Pagamento> pagamentoCaptor = ArgumentCaptor.forClass(Pagamento.class);
        verify(pagamentoRepository).save(pagamentoCaptor.capture());
        assertThat(pagamentoCaptor.getValue().isPendente()).isTrue();
        assertThat(pagamentoCaptor.getValue().getTentativas()).isGreaterThan(tentativasAntes);

        verify(eventPublisher, never()).publishPagamentoAprovado(any());
    }
}
