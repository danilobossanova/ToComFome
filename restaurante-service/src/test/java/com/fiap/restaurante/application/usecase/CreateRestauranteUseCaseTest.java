package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.dto.CreateRestauranteCommand;
import com.fiap.restaurante.application.dto.RestauranteResponse;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Restaurante;
import com.fiap.restaurante.domain.exception.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
 * Testes unitarios para o caso de uso {@link CreateRestauranteUseCase}.
 *
 * <p>Utiliza o padrao AAA (Arrange, Act, Assert).</p>
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class CreateRestauranteUseCaseTest {

    @Mock
    private RestauranteRepositoryPort restauranteRepository;

    private CreateRestauranteUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateRestauranteUseCase(restauranteRepository);
    }

    @Test
    @DisplayName("Deve criar restaurante com sucesso")
    void deveCriarRestauranteComSucesso() {
        // Arrange
        UUID donoId = UUID.randomUUID();
        CreateRestauranteCommand command = new CreateRestauranteCommand(
                "Restaurante Bom Sabor", "Rua A, 100", "(11) 99999-9999"
        );
        when(restauranteRepository.findByDonoId(donoId)).thenReturn(Optional.empty());
        when(restauranteRepository.save(any(Restaurante.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        RestauranteResponse response = useCase.execute(command, donoId);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.nome()).isEqualTo("Restaurante Bom Sabor");
        assertThat(response.endereco()).isEqualTo("Rua A, 100");
        assertThat(response.telefone()).isEqualTo("(11) 99999-9999");
        assertThat(response.donoId()).isEqualTo(donoId);
        assertThat(response.ativo()).isTrue();
        assertThat(response.id()).isNotNull();

        verify(restauranteRepository).findByDonoId(donoId);
        verify(restauranteRepository).save(any(Restaurante.class));
    }

    @Test
    @DisplayName("Deve lancar excecao quando dono ja possui restaurante")
    void deveLancarExcecaoQuandoDonoJaPossuiRestaurante() {
        // Arrange
        UUID donoId = UUID.randomUUID();
        CreateRestauranteCommand command = new CreateRestauranteCommand(
                "Restaurante Bom Sabor", "Rua A, 100", "(11) 99999-9999"
        );

        Restaurante existente = new Restaurante(
                UUID.randomUUID(), "Outro Restaurante", "Rua B", "11111",
                donoId, true, LocalDateTime.now(), LocalDateTime.now()
        );
        when(restauranteRepository.findByDonoId(donoId)).thenReturn(Optional.of(existente));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command, donoId))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Dono ja possui um restaurante cadastrado");

        verify(restauranteRepository).findByDonoId(donoId);
        verify(restauranteRepository, never()).save(any(Restaurante.class));
    }
}
