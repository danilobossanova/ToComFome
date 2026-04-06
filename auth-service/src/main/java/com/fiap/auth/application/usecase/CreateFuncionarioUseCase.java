package com.fiap.auth.application.usecase;

import com.fiap.auth.application.dto.CreateFuncionarioCommand;
import com.fiap.auth.application.dto.UserResponse;
import com.fiap.auth.application.port.input.CreateFuncionarioPort;
import com.fiap.auth.application.port.output.PasswordEncoderPort;
import com.fiap.auth.application.port.output.UserRepositoryPort;
import com.fiap.auth.domain.entity.User;
import com.fiap.auth.domain.exception.DomainException;
import com.fiap.auth.domain.exception.UserAlreadyExistsException;
import com.fiap.auth.domain.exception.UserNotFoundException;
import com.fiap.auth.domain.valueobject.Email;
import com.fiap.auth.domain.valueobject.Role;
import com.fiap.auth.domain.valueobject.UuidV7;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Caso de uso para criacao de um funcionario de restaurante.
 *
 * <p>O funcionario e vinculado ao restaurante do dono que o esta criando.
 * Somente usuarios com role DONO_RESTAURANTE podem executar este caso de uso.</p>
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class CreateFuncionarioUseCase implements CreateFuncionarioPort {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param userRepository  porta de persistencia de usuarios
     * @param passwordEncoder porta de codificacao de senhas
     */
    public CreateFuncionarioUseCase(UserRepositoryPort userRepository,
                                    PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Executa a criacao de um funcionario vinculado ao restaurante do dono.
     *
     * <p>Fluxo:
     * <ol>
     *   <li>Verifica se o dono existe e possui role DONO_RESTAURANTE</li>
     *   <li>Obtem o restauranteId do dono</li>
     *   <li>Verifica se o email nao esta cadastrado</li>
     *   <li>Cria o usuario com role FUNCIONARIO</li>
     *   <li>Persiste e retorna o UserResponse</li>
     * </ol></p>
     *
     * @param command comando com os dados do funcionario
     * @param donoId  identificador do dono do restaurante
     * @return dados do funcionario criado
     * @throws UserNotFoundException      se o dono nao for encontrado
     * @throws DomainException            se o usuario nao for DONO_RESTAURANTE
     * @throws UserAlreadyExistsException se o email ja estiver cadastrado
     */
    @Override
    public UserResponse execute(CreateFuncionarioCommand command, UUID donoId) {
        User dono = userRepository.findById(donoId)
                .orElseThrow(() -> new UserNotFoundException(donoId));

        if (dono.obterRole() != Role.DONO_RESTAURANTE) {
            throw new DomainException("Somente donos de restaurante podem criar funcionarios");
        }

        UUID restauranteId = dono.obterRestauranteId();

        if (userRepository.existsByEmail(command.email())) {
            throw new UserAlreadyExistsException(command.email());
        }

        Email email = new Email(command.email());
        String senhaCodificada = passwordEncoder.encode(command.senha());
        LocalDateTime agora = LocalDateTime.now();

        User funcionario = new User(
                UuidV7.generate(),
                command.nome(),
                email,
                senhaCodificada,
                Role.FUNCIONARIO,
                restauranteId,
                true,
                agora,
                agora
        );

        User salvo = userRepository.save(funcionario);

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
