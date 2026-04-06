package com.fiap.auth.application.usecase;

import com.fiap.auth.application.dto.AuthResponse;
import com.fiap.auth.application.dto.AuthenticateCommand;
import com.fiap.auth.application.port.input.AuthenticatePort;
import com.fiap.auth.application.port.output.PasswordEncoderPort;
import com.fiap.auth.application.port.output.TokenProviderPort;
import com.fiap.auth.application.port.output.UserRepositoryPort;
import com.fiap.auth.domain.entity.User;
import com.fiap.auth.domain.exception.InvalidCredentialsException;

/**
 * Caso de uso para autenticacao de usuario.
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class AuthenticateUseCase implements AuthenticatePort {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenProviderPort tokenProvider;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param userRepository  porta de persistencia de usuarios
     * @param passwordEncoder porta de codificacao de senhas
     * @param tokenProvider   porta de geracao de tokens
     */
    public AuthenticateUseCase(UserRepositoryPort userRepository,
                               PasswordEncoderPort passwordEncoder,
                               TokenProviderPort tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Executa a autenticacao do usuario.
     *
     * <p>Fluxo:
     * <ol>
     *   <li>Busca usuario pelo email</li>
     *   <li>Verifica se o usuario esta ativo</li>
     *   <li>Valida a senha</li>
     *   <li>Gera token JWT</li>
     *   <li>Retorna AuthResponse</li>
     * </ol></p>
     *
     * @param command comando com email e senha
     * @return dados da autenticacao com token JWT
     * @throws InvalidCredentialsException se as credenciais forem invalidas
     */
    @Override
    public AuthResponse execute(AuthenticateCommand command) {
        User user = userRepository.findByEmail(command.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.isAtivo()) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(command.senha(), user.obterSenha())) {
            throw new InvalidCredentialsException();
        }

        String token = tokenProvider.generateToken(user);

        return new AuthResponse(
                token,
                user.obterIdUsuario(),
                user.obterNome(),
                user.obterEmail().valor(),
                user.obterRole().name()
        );
    }
}
