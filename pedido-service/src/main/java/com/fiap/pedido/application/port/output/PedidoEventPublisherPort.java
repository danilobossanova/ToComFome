package com.fiap.pedido.application.port.output;

import com.fiap.pedido.application.dto.PedidoCriadoEvent;

/**
 * Porta de saida para publicacao de eventos de pedido.
 *
 * @author Danilo Fernando
 */
public interface PedidoEventPublisherPort {

    /**
     * Publica evento de pedido criado e confirmado.
     *
     * @param event evento com dados do pedido
     */
    void publishPedidoCriado(PedidoCriadoEvent event);
}
