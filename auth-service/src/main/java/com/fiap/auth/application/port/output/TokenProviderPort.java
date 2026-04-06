package com.fiap.auth.application.port.output;

import com.fiap.auth.domain.entity.User;

import java.util.UUID;

/**
 * Porta de saida para geracao e validacao de tokens JWT.
 *
 * <p>Padrao utilizado: Output Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface TokenProviderPort {

    /**
     * Gera um token JWT para o usuario informado.
     *
     * @param user usuario autenticado
     * @return token JWT
     */
    String generateToken(User user);

    /**
     * Extrai o identificador do usuario a partir do token.
     *
     * @param token token JWT
     * @return UUID do usuario
     */
    UUID extractUserId(String token);

    /**
     * Extrai o papel (role) do usuario a partir do token.
     *
     * @param token token JWT
     * @return role do usuario
     */
    String extractRole(String token);

    /**
     * Verifica se o token e valido.
     *
     * @param token token JWT
     * @return {@code true} se o token for valido
     */
    boolean isTokenValid(String token);
}
