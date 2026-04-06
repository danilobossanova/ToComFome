package com.fiap.pedido.application.dto;

import java.util.UUID;

/**
 * Comando para criacao de um item de pedido.
 *
 * @param produtoId  identificador do produto
 * @param quantidade quantidade desejada
 * @author Danilo Fernando
 */
public record ItemCommand(
        UUID produtoId,
        int quantidade
) {
}
