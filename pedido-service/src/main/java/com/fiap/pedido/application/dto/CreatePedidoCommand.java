package com.fiap.pedido.application.dto;

import java.util.List;
import java.util.UUID;

/**
 * Comando para criacao de um novo pedido.
 *
 * @param restauranteId identificador do restaurante
 * @param itens         lista de itens do pedido
 * @author Danilo Fernando
 */
public record CreatePedidoCommand(
        UUID restauranteId,
        List<ItemCommand> itens
) {
}
