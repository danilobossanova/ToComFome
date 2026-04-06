package com.fiap.pedido.domain.exception;

import java.util.UUID;

/**
 * Excecao lancada quando um pedido nao e encontrado.
 *
 * @author Danilo Fernando
 */
public class PedidoNotFoundException extends DomainException {

    /**
     * Cria uma nova excecao para pedido nao encontrado.
     *
     * @param id identificador do pedido
     */
    public PedidoNotFoundException(UUID id) {
        super("Pedido nao encontrado: " + id);
    }
}
