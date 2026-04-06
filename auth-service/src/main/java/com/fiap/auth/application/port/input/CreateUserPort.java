package com.fiap.auth.application.port.input;

import com.fiap.auth.application.dto.CreateUserCommand;
import com.fiap.auth.application.dto.UserResponse;

/**
 * Porta de entrada para o caso de uso de criacao de usuario.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface CreateUserPort {

    /**
     * Executa a criacao de um novo usuario.
     *
     * @param command comando contendo os dados do usuario
     * @return dados do usuario criado
     */
    UserResponse execute(CreateUserCommand command);
}
