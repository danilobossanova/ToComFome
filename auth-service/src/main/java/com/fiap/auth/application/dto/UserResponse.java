package com.fiap.auth.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de resposta contendo os dados do usuario.
 *
 * @author Danilo Fernando
 *
 * @param id             identificador unico
 * @param nome           nome do usuario
 * @param email          email do usuario
 * @param role           papel do usuario
 * @param restauranteId  identificador do restaurante associado
 * @param ativo          indica se o usuario esta ativo
 * @param createdAt      data de criacao
 */
public record UserResponse(
        UUID id,
        String nome,
        String email,
        String role,
        UUID restauranteId,
        boolean ativo,
        LocalDateTime createdAt
) {
}
