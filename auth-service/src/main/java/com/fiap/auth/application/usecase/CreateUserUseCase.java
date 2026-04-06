package com.fiap.auth.application.usecase;

import com.fiap.auth.application.dto.CreateUserCommand;
import com.fiap.auth.application.dto.UserResponse;
import com.fiap.auth.application.port.input.CreateUserPort;
import com.fiap.auth.application.port.output.PasswordEncoderPort;
import com.fiap.auth.application.port.output.UserRepositoryPort;
import com.fiap.auth.domain.entity.User;
import com.fiap.auth.domain.exception.UserAlreadyExistsException;
import com.fiap.auth.domain.valueobject.Email;
import com.fiap.auth.domain.valueobject.Role;
import com.fiap.auth.domain.valueobject.UuidV7;

import java.time.LocalDateTime;

/**
 * Caso de uso para criacao de um novo usuario no sistema.
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class CreateUserUseCase implements CreateUserPort {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param userRepository  porta de persistencia de usuarios
     * @param passwordEncoder porta de codificacao de senhas
     */
    public CreateUserUseCase(UserRepositoryPort userRepository,
                             PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Executa a criacao de um novo usuario.
     *
     * <p>Fluxo:
     * <ol>
     *   <li>Verifica se o email ja esta cadastrado</li>
     *   <li>Cria o value object Email (validacao de formato)</li>
     *   <li>Codifica a senha</li>
     *   <li>Cria a entidade User com UUID v7</li>
     *   <li>Persiste e retorna o UserResponse</li>
     * </ol></p>
     *
     * @param command comando com os dados do usuario
     * @return dados do usuario criado
     * @throws UserAlreadyExistsException se o email ja estiver cadastrado
     */
    @Override
    public UserResponse execute(CreateUserCommand command) {
        if (userRepository.existsByEmail(command.email())) {
            throw new UserAlreadyExistsException(command.email());
        }

        Email email = new Email(command.email());
        String senhaCodificada = passwordEncoder.encode(command.senha());
        Role role = Role.valueOf(command.role());
        LocalDateTime agora = LocalDateTime.now();

        User user = new User(
                UuidV7.generate(),
                command.nome(),
                email,
                senhaCodificada,
                role,
                null,
                true,
                agora,
                agora
        );

        User salvo = userRepository.save(user);

        return toResponse(salvo);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.obterIdUsuario(),
                user.obterNome(),
                user.obterEmail().valor(),
                user.obterRole().name(),
                user.obterRestauranteId(),
                user.isAtivo(),
                user.obterCreatedAt()
        );
    }
}
