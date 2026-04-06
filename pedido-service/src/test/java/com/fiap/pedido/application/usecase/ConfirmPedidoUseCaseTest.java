package com.fiap.pedido.application.usecase;

import com.fiap.pedido.application.dto.PedidoCriadoEvent;
import com.fiap.pedido.application.dto.PedidoResponse;
import com.fiap.pedido.application.port.output.PedidoEventPublisherPort;
import com.fiap.pedido.application.port.output.PedidoRepositoryPort;
import com.fiap.pedido.domain.entity.ItemPedido;
import com.fiap.pedido.domain.entity.Pedido;
import com.fiap.pedido.domain.exception.AccessDeniedException;
import com.fiap.pedido.domain.valueobject.StatusPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios para o caso de uso de confirmacao de pedidos.
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class ConfirmPedidoUseCaseTest {

    @Mock
    private PedidoRepositoryPort pedidoRepository;

    @Mock
    private PedidoEventPublisherPort eventPublisher;

    private ConfirmPedidoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ConfirmPedidoUseCase(pedidoRepository, eventPublisher);
    }

    @Test
    @DisplayName("Deve confirmar pedido e publicar evento com sucesso")
    void deveConfirmarPedidoEPublicarEventoComSucesso() {
        // Arrange
        UUID clienteId = UUID.randomUUID();
        UUID pedidoId = UUID.randomUUID();

        Pedido pedido = criarPedido(pedidoId, clienteId);
        when(pedidoRepository.findById(pedidoId)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PedidoResponse response = useCase.execute(pedidoId, clienteId);

        // Assert
        assertThat(response.status()).isEqualTo(StatusPedido.CONFIRMADO.name());
        verify(eventPublisher).publishPedidoCriado(any(PedidoCriadoEvent.class));
    }

    @Test
    @DisplayName("Deve lancar excecao quando pedido nao pertence ao cliente")
    void deveLancarExcecaoQuandoPedidoNaoPertenceAoCliente() {
        // Arrange
        UUID clienteId = UUID.randomUUID();
        UUID outroClienteId = UUID.randomUUID();
        UUID pedidoId = UUID.randomUUID();

        Pedido pedido = criarPedido(pedidoId, clienteId);
        when(pedidoRepository.findById(pedidoId)).thenReturn(Optional.of(pedido));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(pedidoId, outroClienteId))
                .isInstanceOf(AccessDeniedException.class);
    }

    private Pedido criarPedido(UUID pedidoId, UUID clienteId) {
        List<ItemPedido> itens = List.of(
                new ItemPedido(UUID.randomUUID(), "Produto", 1, new BigDecimal("10.00"))
        );
        return new Pedido(pedidoId, clienteId, UUID.randomUUID(), itens,
                StatusPedido.AGUARDANDO_CONFIRMACAO, new BigDecimal("10.00"),
                java.time.LocalDateTime.now(), java.time.LocalDateTime.now());
    }
}
