package com.fiap.restaurante.domain.entity;

import com.fiap.restaurante.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios para a entidade {@link Produto}.
 *
 * @author Danilo Fernando
 */
class ProdutoTest {

    private static final UUID ID = UUID.randomUUID();
    private static final UUID RESTAURANTE_ID = UUID.randomUUID();
    private static final String NOME = "Pizza Margherita";
    private static final String DESCRICAO = "Pizza com molho de tomate e mussarela";
    private static final BigDecimal PRECO = new BigDecimal("39.90");
    private static final String IMAGEM_URL = "https://example.com/pizza.jpg";
    private static final LocalDateTime AGORA = LocalDateTime.now();

    @Test
    @DisplayName("Deve criar produto com dados validos")
    void deveCriarProdutoComDadosValidos() {
        // Arrange & Act
        Produto produto = new Produto(ID, NOME, DESCRICAO, PRECO, IMAGEM_URL, RESTAURANTE_ID,
                false, true, AGORA, AGORA);

        // Assert
        assertThat(produto.obterId()).isEqualTo(ID);
        assertThat(produto.obterNome()).isEqualTo(NOME);
        assertThat(produto.obterDescricao()).isEqualTo(DESCRICAO);
        assertThat(produto.obterPreco()).isEqualTo(PRECO);
        assertThat(produto.obterImagemUrl()).isEqualTo(IMAGEM_URL);
        assertThat(produto.obterRestauranteId()).isEqualTo(RESTAURANTE_ID);
        assertThat(produto.isPublicado()).isFalse();
        assertThat(produto.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Deve falhar ao criar produto com nome em branco")
    void deveFalharAoCriarProdutoComNomeEmBranco() {
        assertThatThrownBy(() -> new Produto(ID, "", DESCRICAO, PRECO, IMAGEM_URL, RESTAURANTE_ID,
                false, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Nome do produto nao pode ser vazio");
    }

    @Test
    @DisplayName("Deve falhar ao criar produto com preco zero")
    void deveFalharAoCriarProdutoComPrecoZero() {
        assertThatThrownBy(() -> new Produto(ID, NOME, DESCRICAO, BigDecimal.ZERO, IMAGEM_URL, RESTAURANTE_ID,
                false, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Preco do produto deve ser maior que zero");
    }

    @Test
    @DisplayName("Deve falhar ao criar produto com preco negativo")
    void deveFalharAoCriarProdutoComPrecoNegativo() {
        assertThatThrownBy(() -> new Produto(ID, NOME, DESCRICAO, new BigDecimal("-10.00"), IMAGEM_URL,
                RESTAURANTE_ID, false, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Preco do produto deve ser maior que zero");
    }

    @Test
    @DisplayName("Deve falhar ao criar produto com restauranteId nulo")
    void deveFalharAoCriarProdutoComRestauranteIdNulo() {
        assertThatThrownBy(() -> new Produto(ID, NOME, DESCRICAO, PRECO, IMAGEM_URL, null,
                false, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("RestauranteId nao pode ser nulo");
    }

    @Test
    @DisplayName("Deve publicar produto")
    void devePublicarProduto() {
        // Arrange
        Produto produto = new Produto(ID, NOME, DESCRICAO, PRECO, IMAGEM_URL, RESTAURANTE_ID,
                false, true, AGORA, AGORA);

        // Act
        produto.publicar();

        // Assert
        assertThat(produto.isPublicado()).isTrue();
    }

    @Test
    @DisplayName("Deve despublicar produto")
    void deveDespublicarProduto() {
        // Arrange
        Produto produto = new Produto(ID, NOME, DESCRICAO, PRECO, IMAGEM_URL, RESTAURANTE_ID,
                true, true, AGORA, AGORA);

        // Act
        produto.despublicar();

        // Assert
        assertThat(produto.isPublicado()).isFalse();
    }

    @Test
    @DisplayName("Deve desativar produto com soft delete")
    void deveDesativarProdutoComSoftDelete() {
        // Arrange
        Produto produto = new Produto(ID, NOME, DESCRICAO, PRECO, IMAGEM_URL, RESTAURANTE_ID,
                false, true, AGORA, AGORA);

        // Act
        produto.desativar();

        // Assert
        assertThat(produto.isAtivo()).isFalse();
    }

    @Test
    @DisplayName("Deve retornar true quando pertence ao restaurante")
    void deveRetornarTrueQuandoPertenceAoRestaurante() {
        // Arrange
        Produto produto = new Produto(ID, NOME, DESCRICAO, PRECO, IMAGEM_URL, RESTAURANTE_ID,
                false, true, AGORA, AGORA);

        // Act & Assert
        assertThat(produto.pertenceAoRestaurante(RESTAURANTE_ID)).isTrue();
    }

    @Test
    @DisplayName("Deve retornar false quando nao pertence ao restaurante")
    void deveRetornarFalseQuandoNaoPertenceAoRestaurante() {
        // Arrange
        Produto produto = new Produto(ID, NOME, DESCRICAO, PRECO, IMAGEM_URL, RESTAURANTE_ID,
                false, true, AGORA, AGORA);

        // Act & Assert
        assertThat(produto.pertenceAoRestaurante(UUID.randomUUID())).isFalse();
    }

    @Test
    @DisplayName("Deve atualizar dados do produto")
    void deveAtualizarDadosDoProduto() {
        // Arrange
        Produto produto = new Produto(ID, NOME, DESCRICAO, PRECO, IMAGEM_URL, RESTAURANTE_ID,
                false, true, AGORA, AGORA);

        // Act
        produto.atualizarDados("Novo Nome", "Nova Descricao", new BigDecimal("49.90"), "https://new.com/img.jpg");

        // Assert
        assertThat(produto.obterNome()).isEqualTo("Novo Nome");
        assertThat(produto.obterDescricao()).isEqualTo("Nova Descricao");
        assertThat(produto.obterPreco()).isEqualTo(new BigDecimal("49.90"));
        assertThat(produto.obterImagemUrl()).isEqualTo("https://new.com/img.jpg");
    }
}
