package com.fiap.pedido.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Resposta com dados de um item do pedido.
 *
 * @param id            identificador do item
 * @param produtoId     identificador do produto
 * @param nomeProduto   nome do produto
 * @param quantidade    quantidade solicitada
 * @param precoUnitario preco unitario do produto
 * @param subtotal      subtotal do item
 * @author Danilo Fernando
 */
public record ItemPedidoResponse(
        UUID id,
        UUID produtoId,
        String nomeProduto,
        int quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {
}
