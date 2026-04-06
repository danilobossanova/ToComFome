package com.fiap.pedido.application.port.input;

import com.fiap.pedido.application.dto.PedidoResponse;

import java.util.UUID;

/**
 * Porta de entrada para confirmacao de pedidos.
 *
 * @author Danilo Fernando
 */
public interface ConfirmPedidoPort {

    /**
     * Confirma um pedido existente.
     *
     * @param pedidoId  identificador do pedido
     * @param clienteId identificador do cliente autenticado
     * @return resposta com dados do pedido confirmado
     */
    PedidoResponse execute(UUID pedidoId, UUID clienteId);
}
