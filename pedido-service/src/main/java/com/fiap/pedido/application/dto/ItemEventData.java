package com.fiap.pedido.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Dados de um item para publicacao em evento.
 *
 * @param produtoId     identificador do produto
 * @param nomeProduto   nome do produto
 * @param quantidade    quantidade solicitada
 * @param precoUnitario preco unitario do produto
 * @author Danilo Fernando
 */
public record ItemEventData(
        UUID produtoId,
        String nomeProduto,
        int quantidade,
        BigDecimal precoUnitario
) {
}
