package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.dto.CreateProdutoCommand;
import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.port.output.ProdutoRepositoryPort;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Produto;
import com.fiap.restaurante.domain.entity.Restaurante;
import com.fiap.restaurante.domain.exception.AccessDeniedException;
import com.fiap.restaurante.domain.exception.RestauranteNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios para o caso de uso {@link CreateProdutoUseCase}.
 *
 * <p>Utiliza o padrao AAA (Arrange, Act, Assert).</p>
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class CreateProdutoUseCaseTest {

    @Mock
    private ProdutoRepositoryPort produtoRepository;

    @Mock
    private RestauranteRepositoryPort restauranteRepository;

    private CreateProdutoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateProdutoUseCase(produtoRepository, restauranteRepository);
    }

    @Test
    @DisplayName("Deve criar produto com sucesso")
    void deveCriarProdutoComSucesso() {
        // Arrange
        UUID donoId = UUID.randomUUID();
        UUID restauranteId = UUID.randomUUID();

        Restaurante restaurante = new Restaurante(
                restauranteId, "Restaurante Teste", "Rua A", "11111",
                donoId, true, LocalDateTime.now(), LocalDateTime.now()
        );

        CreateProdutoCommand command = new CreateProdutoCommand(
                "Pizza Margherita", "Pizza com tomate e mussarela",
                new BigDecimal("39.90"), "https://example.com/pizza.jpg"
        );

        when(restauranteRepository.findById(restauranteId)).thenReturn(Optional.of(restaurante));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ProdutoResponse response = useCase.execute(restauranteId, command, donoId);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.nome()).isEqualTo("Pizza Margherita");
        assertThat(response.preco()).isEqualTo(new BigDecimal("39.90"));
        assertThat(response.restauranteId()).isEqualTo(restauranteId);
        assertThat(response.publicado()).isFalse();
        assertThat(response.ativo()).isTrue();

        verify(restauranteRepository).findById(restauranteId);
        verify(produtoRepository).save(any(Produto.class));
    }

    @Test
    @DisplayName("Deve lancar excecao quando restaurante nao encontrado")
    void deveLancarExcecaoQuandoRestauranteNaoEncontrado() {
        // Arrange
        UUID donoId = UUID.randomUUID();
        UUID restauranteId = UUID.randomUUID();

        CreateProdutoCommand command = new CreateProdutoCommand(
                "Pizza", "Descricao", new BigDecimal("30.00"), null
        );

        when(restauranteRepository.findById(restauranteId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(restauranteId, command, donoId))
                .isInstanceOf(RestauranteNotFoundException.class);

        verify(restauranteRepository).findById(restauranteId);
        verify(produtoRepository, never()).save(any(Produto.class));
    }

    @Test
    @DisplayName("Deve lancar excecao quando dono nao e proprietario do restaurante")
    void deveLancarExcecaoQuandoDonoNaoEProprietario() {
        // Arrange
        UUID donoId = UUID.randomUUID();
        UUID outroDonoId = UUID.randomUUID();
        UUID restauranteId = UUID.randomUUID();

        Restaurante restaurante = new Restaurante(
                restauranteId, "Restaurante Teste", "Rua A", "11111",
                outroDonoId, true, LocalDateTime.now(), LocalDateTime.now()
        );

        CreateProdutoCommand command = new CreateProdutoCommand(
                "Pizza", "Descricao", new BigDecimal("30.00"), null
        );

        when(restauranteRepository.findById(restauranteId)).thenReturn(Optional.of(restaurante));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(restauranteId, command, donoId))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permissao");

        verify(restauranteRepository).findById(restauranteId);
        verify(produtoRepository, never()).save(any(Produto.class));
    }
}
