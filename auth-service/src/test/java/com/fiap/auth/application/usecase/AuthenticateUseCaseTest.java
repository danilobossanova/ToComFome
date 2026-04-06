package com.fiap.auth.application.usecase;

import com.fiap.auth.application.dto.AuthResponse;
import com.fiap.auth.application.dto.AuthenticateCommand;
import com.fiap.auth.application.port.output.PasswordEncoderPort;
import com.fiap.auth.application.port.output.TokenProviderPort;
import com.fiap.auth.application.port.output.UserRepositoryPort;
import com.fiap.auth.domain.entity.User;
import com.fiap.auth.domain.exception.InvalidCredentialsException;
import com.fiap.auth.domain.valueobject.Email;
import com.fiap.auth.domain.valueobject.Role;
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
 * Testes unitarios para o caso de uso {@link AuthenticateUseCase}.
 *
 * <p>Utiliza o padrao AAA (Arrange, Act, Assert).</p>
 *
 * @author Danilo Fernando
 */
@ExtendWith(MockitoExtension.class)
class AuthenticateUseCaseTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PasswordEncoderPort passwordEncoder;

    @Mock
    private TokenProviderPort tokenProvider;

    private AuthenticateUseCase useCase;

    private static final UUID USER_ID = UUID.randomUUID();
    private static final LocalDateTime AGORA = LocalDateTime.now();

    @BeforeEach
    void setUp() {
        useCase = new AuthenticateUseCase(userRepository, passwordEncoder, tokenProvider);
    }

    @Test
    @DisplayName("Deve autenticar usuario com sucesso e retornar token")
    void deveAutenticarUsuarioComSucessoERetornarToken() {
        // Arrange
        AuthenticateCommand command = new AuthenticateCommand("joao@email.com", "senha123");
        User user = criarUsuarioAtivo();

        when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senha123", "senhaCodificada")).thenReturn(true);
        when(tokenProvider.generateToken(user)).thenReturn("jwt-token-gerado");

        // Act
        AuthResponse response = useCase.execute(command);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.token()).isEqualTo("jwt-token-gerado");
        assertThat(response.userId()).isEqualTo(USER_ID);
        assertThat(response.nome()).isEqualTo("Joao Silva");
        assertThat(response.email()).isEqualTo("joao@email.com");
        assertThat(response.role()).isEqualTo("CLIENTE");

        verify(userRepository).findByEmail("joao@email.com");
        verify(passwordEncoder).matches("senha123", "senhaCodificada");
        verify(tokenProvider).generateToken(user);
    }

    @Test
    @DisplayName("Deve lancar excecao quando email nao encontrado")
    void deveLancarExcecaoQuandoEmailNaoEncontrado() {
        // Arrange
        AuthenticateCommand command = new AuthenticateCommand("inexistente@email.com", "senha123");
        when(userRepository.findByEmail("inexistente@email.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(tokenProvider, never()).generateToken(any());
    }

    @Test
    @DisplayName("Deve lancar excecao quando senha incorreta")
    void deveLancarExcecaoQuandoSenhaIncorreta() {
        // Arrange
        AuthenticateCommand command = new AuthenticateCommand("joao@email.com", "senhaErrada");
        User user = criarUsuarioAtivo();

        when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senhaErrada", "senhaCodificada")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(tokenProvider, never()).generateToken(any());
    }

    @Test
    @DisplayName("Deve lancar excecao quando usuario esta inativo")
    void deveLancarExcecaoQuandoUsuarioEstaInativo() {
        // Arrange
        AuthenticateCommand command = new AuthenticateCommand("joao@email.com", "senha123");
        User user = new User(USER_ID, "Joao Silva", new Email("joao@email.com"),
                "senhaCodificada", Role.CLIENTE, null, false, AGORA, AGORA);

        when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(user));

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(tokenProvider, never()).generateToken(any());
    }

    private User criarUsuarioAtivo() {
        return new User(USER_ID, "Joao Silva", new Email("joao@email.com"),
                "senhaCodificada", Role.CLIENTE, null, true, AGORA, AGORA);
    }
}
