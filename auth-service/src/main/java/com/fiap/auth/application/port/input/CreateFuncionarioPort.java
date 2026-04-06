package com.fiap.auth.application.port.input;

import com.fiap.auth.application.dto.CreateFuncionarioCommand;
import com.fiap.auth.application.dto.UserResponse;

import java.util.UUID;

/**
 * Porta de entrada para o caso de uso de criacao de funcionario.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface CreateFuncionarioPort {

    /**
     * Executa a criacao de um funcionario vinculado ao restaurante do dono.
     *
     * @param command comando contendo os dados do funcionario
     * @param donoId  identificador do dono do restaurante que esta criando o funcionario
     * @return dados do funcionario criado
     */
    UserResponse execute(CreateFuncionarioCommand command, UUID donoId);
}
