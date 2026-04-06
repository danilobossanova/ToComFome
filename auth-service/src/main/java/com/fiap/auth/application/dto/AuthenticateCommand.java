package com.fiap.auth.application.dto;

/**
 * Comando para autenticacao de usuario.
 *
 * <p>Padrao utilizado: Command (CQRS).</p>
 *
 * @author Danilo Fernando
 *
 * @param email email do usuario
 * @param senha senha em texto plano
 */
public record AuthenticateCommand(
        String email,
        String senha
) {
}
