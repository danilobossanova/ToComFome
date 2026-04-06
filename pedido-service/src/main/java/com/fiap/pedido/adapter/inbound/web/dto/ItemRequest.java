package com.fiap.pedido.adapter.inbound.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

/**
 * DTO de requisicao para um item do pedido.
 *
 * @author Danilo Fernando
 */
public record ItemRequest(

        @NotNull(message = "produtoId e obrigatorio")
        UUID produtoId,

        @Positive(message = "quantidade deve ser maior que zero")
        int quantidade
) {
}
