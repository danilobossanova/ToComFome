package com.fiap.pedido.application.usecase;

import com.fiap.pedido.application.dto.CreatePedidoCommand;
import com.fiap.pedido.application.dto.ItemCommand;
import com.fiap.pedido.application.dto.PedidoResponse;
import com.fiap.pedido.application.dto.ProdutoInfo;
import com.fiap.pedido.application.port.output.CardapioValidatorPort;
import com.fiap.pedido.application.port.output.PedidoRepositoryPort;
import com.fiap.pedido.domain.entity.Pedido;
import com.fiap.pedido.domain.exception.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios para o caso de uso de criacao de pedidos.
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class CreatePedidoUseCaseTest {

    @Mock
    private PedidoRepositoryPort pedidoRepository;

    @Mock
    private CardapioValidatorPort cardapioValidator;

    private CreatePedidoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreatePedidoUseCase(pedidoRepository, cardapioValidator);
    }

    @Test
    @DisplayName("Deve criar pedido com sucesso")
    void deveCriarPedidoComSucesso() {
        // Arrange
        UUID clienteId = UUID.randomUUID();
        UUID restauranteId = UUID.randomUUID();
        UUID produtoId = UUID.randomUUID();

        CreatePedidoCommand command = new CreatePedidoCommand(
                restauranteId,
                List.of(new ItemCommand(produtoId, 2))
        );

        ProdutoInfo produtoInfo = new ProdutoInfo(produtoId, "Hamburguer", new BigDecimal("25.00"));
        when(cardapioValidator.validateProdutos(eq(restauranteId), any())).thenReturn(List.of(produtoInfo));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PedidoResponse response = useCase.execute(command, clienteId);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.clienteId()).isEqualTo(clienteId);
        assertThat(response.restauranteId()).isEqualTo(restauranteId);
        assertThat(response.itens()).hasSize(1);
        assertThat(response.valorTotal()).isEqualByComparingTo(new BigDecimal("50.00"));
    }

    @Test
    @DisplayName("Deve lancar excecao quando produto nao encontrado no cardapio")
    void deveLancarExcecaoQuandoProdutoNaoEncontrado() {
        // Arrange
        UUID clienteId = UUID.randomUUID();
        UUID restauranteId = UUID.randomUUID();
        UUID produtoId = UUID.randomUUID();

        CreatePedidoCommand command = new CreatePedidoCommand(
                restauranteId,
                List.of(new ItemCommand(produtoId, 1))
        );

        when(cardapioValidator.validateProdutos(eq(restauranteId), any())).thenReturn(List.of());

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command, clienteId))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("nao encontrado");
    }
}
