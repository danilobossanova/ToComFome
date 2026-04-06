package com.fiap.pedido.application.port.input;

import com.fiap.pedido.application.dto.CreatePedidoCommand;
import com.fiap.pedido.application.dto.PedidoResponse;

import java.util.UUID;

/**
 * Porta de entrada para criacao de pedidos.
 *
 * @author Danilo Fernando
 */
public interface CreatePedidoPort {

    /**
     * Executa a criacao de um novo pedido.
     *
     * @param command   dados do pedido a ser criado
     * @param clienteId identificador do cliente autenticado
     * @return resposta com dados do pedido criado
     */
    PedidoResponse execute(CreatePedidoCommand command, UUID clienteId);
}
