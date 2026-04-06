package com.fiap.auth.application.port.input;

import com.fiap.auth.application.dto.AuthResponse;
import com.fiap.auth.application.dto.AuthenticateCommand;

/**
 * Porta de entrada para o caso de uso de autenticacao.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface AuthenticatePort {

    /**
     * Executa a autenticacao do usuario.
     *
     * @param command comando contendo email e senha
     * @return dados da autenticacao com token JWT
     */
    AuthResponse execute(AuthenticateCommand command);
}
