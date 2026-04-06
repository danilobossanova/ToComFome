package com.fiap.restaurante.adapter.inbound.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de requisicao para atualizacao de restaurante com validacoes de Bean Validation.
 *
 * @author Danilo Fernando
 *
 * @param nome     novo nome do restaurante
 * @param endereco novo endereco do restaurante
 * @param telefone novo telefone do restaurante
 */
public record UpdateRestauranteRequest(

        @NotBlank(message = "Nome e obrigatorio")
        String nome,

        String endereco,

        String telefone
) {
}
