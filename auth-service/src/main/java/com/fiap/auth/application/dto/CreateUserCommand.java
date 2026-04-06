package com.fiap.auth.application.dto;

/**
 * Comando para criacao de um novo usuario.
 *
 * <p>Padrao utilizado: Command (CQRS).</p>
 *
 * @author Danilo Fernando
 *
 * @param nome  nome do usuario
 * @param email email do usuario
 * @param senha senha em texto plano
 * @param role  papel do usuario (String para desacoplamento do enum)
 */
public record CreateUserCommand(
        String nome,
        String email,
        String senha,
        String role
) {
}
