package com.fiap.restaurante.domain.exception;

import java.util.UUID;

/**
 * Excecao lancada quando um produto nao e encontrado.
 *
 * <p>Padrao utilizado: Domain Exception (DDD).</p>
 *
 * @author Danilo Fernando
 */
public class ProdutoNotFoundException extends DomainException {

    /**
     * Cria uma nova excecao indicando que o produto nao foi encontrado.
     *
     * @param id identificador do produto
     */
    public ProdutoNotFoundException(UUID id) {
        super("Produto nao encontrado com id: " + id);
    }
}
