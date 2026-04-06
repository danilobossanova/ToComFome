package com.fiap.restaurante.domain.entity;

import com.fiap.restaurante.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios para a entidade {@link Restaurante}.
 *
 * @author Danilo Fernando
 */
class RestauranteTest {

    private static final UUID ID = UUID.randomUUID();
    private static final UUID DONO_ID = UUID.randomUUID();
    private static final String NOME = "Restaurante Teste";
    private static final String ENDERECO = "Rua Teste, 123";
    private static final String TELEFONE = "(11) 99999-9999";
    private static final LocalDateTime AGORA = LocalDateTime.now();

    @Test
    @DisplayName("Deve criar restaurante com dados validos")
    void deveCriarRestauranteComDadosValidos() {
        // Arrange & Act
        Restaurante restaurante = new Restaurante(ID, NOME, ENDERECO, TELEFONE, DONO_ID, true, AGORA, AGORA);

        // Assert
        assertThat(restaurante.obterIdRestaurante()).isEqualTo(ID);
        assertThat(restaurante.obterNome()).isEqualTo(NOME);
        assertThat(restaurante.obterEndereco()).isEqualTo(ENDERECO);
        assertThat(restaurante.obterTelefone()).isEqualTo(TELEFONE);
        assertThat(restaurante.obterDonoId()).isEqualTo(DONO_ID);
        assertThat(restaurante.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Deve falhar ao criar restaurante com nome em branco")
    void deveFalharAoCriarRestauranteComNomeEmBranco() {
        assertThatThrownBy(() -> new Restaurante(ID, "", ENDERECO, TELEFONE, DONO_ID, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Nome do restaurante nao pode ser vazio");
    }

    @Test
    @DisplayName("Deve falhar ao criar restaurante com nome nulo")
    void deveFalharAoCriarRestauranteComNomeNulo() {
        assertThatThrownBy(() -> new Restaurante(ID, null, ENDERECO, TELEFONE, DONO_ID, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Nome do restaurante nao pode ser vazio");
    }

    @Test
    @DisplayName("Deve falhar ao criar restaurante com donoId nulo")
    void deveFalharAoCriarRestauranteComDonoIdNulo() {
        assertThatThrownBy(() -> new Restaurante(ID, NOME, ENDERECO, TELEFONE, null, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("DonoId nao pode ser nulo");
    }

    @Test
    @DisplayName("Deve retornar true quando pertence ao dono")
    void deveRetornarTrueQuandoPertenceAoDono() {
        // Arrange
        Restaurante restaurante = new Restaurante(ID, NOME, ENDERECO, TELEFONE, DONO_ID, true, AGORA, AGORA);

        // Act & Assert
        assertThat(restaurante.pertenceAoDono(DONO_ID)).isTrue();
    }

    @Test
    @DisplayName("Deve retornar false quando nao pertence ao dono")
    void deveRetornarFalseQuandoNaoPertenceAoDono() {
        // Arrange
        Restaurante restaurante = new Restaurante(ID, NOME, ENDERECO, TELEFONE, DONO_ID, true, AGORA, AGORA);

        // Act & Assert
        assertThat(restaurante.pertenceAoDono(UUID.randomUUID())).isFalse();
    }

    @Test
    @DisplayName("Deve desativar restaurante")
    void deveDesativarRestaurante() {
        // Arrange
        Restaurante restaurante = new Restaurante(ID, NOME, ENDERECO, TELEFONE, DONO_ID, true, AGORA, AGORA);

        // Act
        restaurante.desativar();

        // Assert
        assertThat(restaurante.isAtivo()).isFalse();
    }

    @Test
    @DisplayName("Deve ativar restaurante")
    void deveAtivarRestaurante() {
        // Arrange
        Restaurante restaurante = new Restaurante(ID, NOME, ENDERECO, TELEFONE, DONO_ID, false, AGORA, AGORA);

        // Act
        restaurante.ativar();

        // Assert
        assertThat(restaurante.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Deve atualizar dados do restaurante")
    void deveAtualizarDadosDoRestaurante() {
        // Arrange
        Restaurante restaurante = new Restaurante(ID, NOME, ENDERECO, TELEFONE, DONO_ID, true, AGORA, AGORA);

        // Act
        restaurante.atualizarDados("Novo Nome", "Novo Endereco", "(11) 88888-8888");

        // Assert
        assertThat(restaurante.obterNome()).isEqualTo("Novo Nome");
        assertThat(restaurante.obterEndereco()).isEqualTo("Novo Endereco");
        assertThat(restaurante.obterTelefone()).isEqualTo("(11) 88888-8888");
    }
}
