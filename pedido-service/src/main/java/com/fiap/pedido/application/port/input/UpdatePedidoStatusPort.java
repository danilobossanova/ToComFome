package com.fiap.pedido.application.port.input;

import java.util.UUID;

/**
 * Porta de entrada para atualizacao de status de pedidos via eventos.
 *
 * @author Danilo Fernando
 */
public interface UpdatePedidoStatusPort {

    /**
     * Atualiza o status de um pedido.
     *
     * @param pedidoId   identificador do pedido
     * @param novoStatus novo status a ser aplicado
     */
    void execute(UUID pedidoId, String novoStatus);
}
