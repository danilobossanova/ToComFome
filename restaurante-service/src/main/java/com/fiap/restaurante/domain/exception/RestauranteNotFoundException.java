package com.fiap.restaurante.domain.exception;

import java.util.UUID;

/**
 * Excecao lancada quando um restaurante nao e encontrado.
 *
 * <p>Padrao utilizado: Domain Exception (DDD).</p>
 *
 * @author Danilo Fernando
 */
public class RestauranteNotFoundException extends DomainException {

    /**
     * Cria uma nova excecao indicando que o restaurante nao foi encontrado.
     *
     * @param id identificador do restaurante
     */
    public RestauranteNotFoundException(UUID id) {
        super("Restaurante nao encontrado com id: " + id);
    }
}
