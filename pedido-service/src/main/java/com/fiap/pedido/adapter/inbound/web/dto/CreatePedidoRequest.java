package com.fiap.pedido.adapter.inbound.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * DTO de requisicao para criacao de pedido.
 *
 * @author Danilo Fernando
 */
public record CreatePedidoRequest(

        @NotNull(message = "restauranteId e obrigatorio")
        UUID restauranteId,

        @NotEmpty(message = "itens nao pode ser vazio")
        @Valid
        List<ItemRequest> itens
) {
}
