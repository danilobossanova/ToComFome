package com.fiap.restaurante.adapter.inbound.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de requisicao para criacao de restaurante com validacoes de Bean Validation.
 *
 * @author Danilo Fernando
 *
 * @param nome     nome do restaurante
 * @param endereco endereco do restaurante
 * @param telefone telefone do restaurante
 */
public record CreateRestauranteRequest(

        @NotBlank(message = "Nome e obrigatorio")
        String nome,

        String endereco,

        String telefone
) {
}
