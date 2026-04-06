package com.fiap.pagamento.domain.exception;

import java.util.UUID;

/**
 * Excecao lancada quando um pagamento nao e encontrado.
 *
 * @author Danilo Fernando
 */
public class PagamentoNotFoundException extends DomainException {

    /**
     * Cria uma nova excecao indicando que o pagamento nao foi encontrado.
     *
     * @param id identificador do pagamento
     */
    public PagamentoNotFoundException(UUID id) {
        super("Pagamento nao encontrado com id: " + id);
    }
}
