package com.fiap.auth.application.usecase;

import com.fiap.auth.application.dto.CreateUserCommand;
import com.fiap.auth.application.dto.UserResponse;
import com.fiap.auth.application.port.output.PasswordEncoderPort;
import com.fiap.auth.application.port.output.UserRepositoryPort;
import com.fiap.auth.domain.entity.User;
import com.fiap.auth.domain.exception.UserAlreadyExistsException;
import com.fiap.auth.domain.valueobject.Email;
import com.fiap.auth.domain.valueobject.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios para o caso de uso {@link CreateUserUseCase}.
 *
 * <p>Utiliza o padrao AAA (Arrange, Act, Assert).</p>
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class CreateUserUseCaseTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    private CreateUserUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateUserUseCase(userRepository, passwordEncoder);
    }

    @Test
    @DisplayName("Deve criar usuario com sucesso")
    void deveCriarUsuarioComSucesso() {
        // Arrange
        CreateUserCommand command = new CreateUserCommand(
                "Joao Silva", "joao@email.com", "senha123", "CLIENTE"
        );
        when(userRepository.existsByEmail("joao@email.com")).thenReturn(false);
        when(passwordEncoder.encode("senha123")).thenReturn("senhaCodificada");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        UserResponse response = useCase.execute(command);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.nome()).isEqualTo("Joao Silva");
        assertThat(response.email()).isEqualTo("joao@email.com");
        assertThat(response.role()).isEqualTo("CLIENTE");
        assertThat(response.ativo()).isTrue();
        assertThat(response.id()).isNotNull();

        verify(userRepository).existsByEmail("joao@email.com");
        verify(passwordEncoder).encode("senha123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lancar excecao quando email ja esta cadastrado")
    void deveLancarExcecaoQuandoEmailJaCadastrado() {
        // Arrange
        CreateUserCommand command = new CreateUserCommand(
                "Joao Silva", "joao@email.com", "senha123", "CLIENTE"
        );
        when(userRepository.existsByEmail("joao@email.com")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("joao@email.com");

        verify(userRepository).existsByEmail("joao@email.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
}
