package com.fiap.auth.application.dto;

import java.util.UUID;

/**
 * DTO de resposta da autenticacao contendo o token JWT e dados do usuario.
 *
 * @author Danilo Fernando
 *
 * @param token  token JWT gerado
 * @param userId identificador do usuario autenticado
 * @param nome   nome do usuario
 * @param email  email do usuario
 * @param role   papel do usuario
 */
public record AuthResponse(
        String token,
        UUID userId,
        String nome,
        String email,
        String role
) {
}
