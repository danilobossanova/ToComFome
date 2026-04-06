package com.fiap.restaurante.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de resposta contendo os dados do restaurante.
 *
 * @author Danilo Fernando
 *
 * @param id        identificador unico
 * @param nome      nome do restaurante
 * @param endereco  endereco do restaurante
 * @param telefone  telefone do restaurante
 * @param donoId    identificador do dono
 * @param ativo     indica se o restaurante esta ativo
 * @param createdAt data de criacao
 */
public record RestauranteResponse(
        UUID id,
        String nome,
        String endereco,
        String telefone,
        UUID donoId,
        boolean ativo,
        LocalDateTime createdAt
) {
}
