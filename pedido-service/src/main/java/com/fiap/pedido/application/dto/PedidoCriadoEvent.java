package com.fiap.pedido.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Evento emitido quando um pedido e criado e confirmado.
 *
 * @param pedidoId      identificador do pedido
 * @param clienteId     identificador do cliente
 * @param restauranteId identificador do restaurante
 * @param valorTotal    valor total do pedido
 * @param itens         lista de itens do evento
 * @author Danilo Fernando
 */
public record PedidoCriadoEvent(
        UUID pedidoId,
        UUID clienteId,
        UUID restauranteId,
        BigDecimal valorTotal,
        List<ItemEventData> itens
) {
}
