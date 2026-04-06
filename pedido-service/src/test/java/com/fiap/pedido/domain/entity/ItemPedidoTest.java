package com.fiap.pedido.domain.entity;

import com.fiap.pedido.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios para a entidade de dominio ItemPedido.
 *
 * @author Danilo Fernando
 */
class ItemPedidoTest {

    @Test
    @DisplayName("Deve criar item com sucesso")
    void deveCriarItemComSucesso() {
        // Arrange & Act
        ItemPedido item = new ItemPedido(UUID.randomUUID(), "Hamburguer", 2, new BigDecimal("15.00"));

        // Assert
        assertThat(item.getId()).isNotNull();
        assertThat(item.getNomeProduto()).isEqualTo("Hamburguer");
        assertThat(item.getQuantidade()).isEqualTo(2);
        assertThat(item.getPrecoUnitario()).isEqualByComparingTo(new BigDecimal("15.00"));
    }

    @Test
    @DisplayName("Deve calcular subtotal corretamente")
    void deveCalcularSubtotalCorretamente() {
        // Arrange
        ItemPedido item = new ItemPedido(UUID.randomUUID(), "Pizza", 3, new BigDecimal("35.50"));

        // Act
        BigDecimal subtotal = item.calcularSubtotal();

        // Assert
        assertThat(subtotal).isEqualByComparingTo(new BigDecimal("106.50"));
    }

    @Test
    @DisplayName("Deve lancar excecao para quantidade invalida")
    void deveLancarExcecaoParaQuantidadeInvalida() {
        // Act & Assert
        assertThatThrownBy(() -> new ItemPedido(UUID.randomUUID(), "Produto", 0, BigDecimal.TEN))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Quantidade");
    }

    @Test
    @DisplayName("Deve lancar excecao para preco invalido")
    void deveLancarExcecaoParaPrecoInvalido() {
        // Act & Assert
        assertThatThrownBy(() -> new ItemPedido(UUID.randomUUID(), "Produto", 1, BigDecimal.ZERO))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Preco unitario");
    }

    @Test
    @DisplayName("Deve lancar excecao para preco nulo")
    void deveLancarExcecaoParaPrecoNulo() {
        // Act & Assert
        assertThatThrownBy(() -> new ItemPedido(UUID.randomUUID(), "Produto", 1, null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Preco unitario");
    }
}
