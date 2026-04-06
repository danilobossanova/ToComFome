package com.fiap.pedido.domain.entity;

import com.fiap.pedido.domain.exception.DomainException;
import com.fiap.pedido.domain.exception.InvalidStatusTransitionException;
import com.fiap.pedido.domain.valueobject.StatusPedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios para a entidade de dominio Pedido.
 *
 * @author Danilo Fernando
 */
class PedidoTest {

    private final UUID clienteId = UUID.randomUUID();
    private final UUID restauranteId = UUID.randomUUID();

    @Test
    @DisplayName("Deve criar pedido com sucesso")
    void deveCriarPedidoComSucesso() {
        // Arrange
        List<ItemPedido> itens = List.of(criarItem(2, new BigDecimal("10.00")));

        // Act
        Pedido pedido = new Pedido(clienteId, restauranteId, itens);

        // Assert
        assertThat(pedido.getId()).isNotNull();
        assertThat(pedido.getClienteId()).isEqualTo(clienteId);
        assertThat(pedido.getRestauranteId()).isEqualTo(restauranteId);
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.AGUARDANDO_CONFIRMACAO);
        assertThat(pedido.getItens()).hasSize(1);
    }

    @Test
    @DisplayName("Deve calcular valor total corretamente")
    void deveCalcularValorTotalCorretamente() {
        // Arrange
        List<ItemPedido> itens = List.of(
                criarItem(2, new BigDecimal("10.00")),
                criarItem(3, new BigDecimal("5.50"))
        );

        // Act
        Pedido pedido = new Pedido(clienteId, restauranteId, itens);

        // Assert
        assertThat(pedido.getValorTotal()).isEqualByComparingTo(new BigDecimal("36.50"));
    }

    @Test
    @DisplayName("Deve confirmar pedido com sucesso")
    void deveConfirmarPedidoComSucesso() {
        // Arrange
        Pedido pedido = criarPedidoValido();

        // Act
        pedido.confirmar();

        // Assert
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.CONFIRMADO);
    }

    @Test
    @DisplayName("Deve lancar excecao ao confirmar pedido ja confirmado")
    void deveLancarExcecaoAoConfirmarPedidoJaConfirmado() {
        // Arrange
        Pedido pedido = criarPedidoValido();
        pedido.confirmar();

        // Act & Assert
        assertThatThrownBy(pedido::confirmar)
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    @DisplayName("Deve marcar pedido como pago com sucesso")
    void deveMarcarPedidoComoPagoComSucesso() {
        // Arrange
        Pedido pedido = criarPedidoValido();
        pedido.confirmar();

        // Act
        pedido.marcarComoPago();

        // Assert
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.PAGO);
    }

    @Test
    @DisplayName("Deve lancar excecao ao marcar como pago sem confirmar")
    void deveLancarExcecaoAoMarcarComoPagoSemConfirmar() {
        // Arrange
        Pedido pedido = criarPedidoValido();

        // Act & Assert
        assertThatThrownBy(pedido::marcarComoPago)
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    @DisplayName("Deve verificar que pedido pertence ao cliente")
    void deveVerificarQuePedidoPertenceAoCliente() {
        // Arrange
        Pedido pedido = criarPedidoValido();

        // Act & Assert
        assertThat(pedido.pertenceAoCliente(clienteId)).isTrue();
        assertThat(pedido.pertenceAoCliente(UUID.randomUUID())).isFalse();
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar pedido sem clienteId")
    void deveLancarExcecaoAoCriarPedidoSemClienteId() {
        // Arrange
        List<ItemPedido> itens = List.of(criarItem(1, BigDecimal.TEN));

        // Act & Assert
        assertThatThrownBy(() -> new Pedido(null, restauranteId, itens))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("ClienteId");
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar pedido sem itens")
    void deveLancarExcecaoAoCriarPedidoSemItens() {
        // Act & Assert
        assertThatThrownBy(() -> new Pedido(clienteId, restauranteId, List.of()))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("ao menos um item");
    }

    @Test
    @DisplayName("Deve marcar pedido como pendente de pagamento")
    void deveMarcarPedidoComoPendentePagamento() {
        // Arrange
        Pedido pedido = criarPedidoValido();
        pedido.confirmar();

        // Act
        pedido.marcarComoPendentePagamento();

        // Assert
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.PENDENTE_PAGAMENTO);
    }

    private Pedido criarPedidoValido() {
        List<ItemPedido> itens = List.of(criarItem(1, new BigDecimal("25.00")));
        return new Pedido(clienteId, restauranteId, itens);
    }

    private ItemPedido criarItem(int quantidade, BigDecimal preco) {
        return new ItemPedido(UUID.randomUUID(), "Produto Teste", quantidade, preco);
    }
}
