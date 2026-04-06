package com.fiap.pedido.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Resposta com dados de um pedido.
 *
 * @param id            identificador do pedido
 * @param clienteId     identificador do cliente
 * @param restauranteId identificador do restaurante
 * @param itens         lista de itens do pedido
 * @param status        status atual do pedido
 * @param valorTotal    valor total do pedido
 * @param createdAt     data de criacao
 * @author Danilo Fernando
 */
public record PedidoResponse(
        UUID id,
        UUID clienteId,
        UUID restauranteId,
        List<ItemPedidoResponse> itens,
        String status,
        BigDecimal valorTotal,
        LocalDateTime createdAt
) {
}
