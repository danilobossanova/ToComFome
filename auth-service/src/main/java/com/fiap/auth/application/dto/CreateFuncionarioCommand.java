package com.fiap.auth.application.dto;

import java.util.UUID;

/**
 * Comando para criacao de um funcionario de restaurante.
 *
 * <p>Padrao utilizado: Command (CQRS).</p>
 *
 * @author Danilo Fernando
 *
 * @param nome           nome do funcionario
 * @param email          email do funcionario
 * @param senha          senha em texto plano
 * @param restauranteId  identificador do restaurante
 */
public record CreateFuncionarioCommand(
        String nome,
        String email,
        String senha,
        UUID restauranteId
) {
}
