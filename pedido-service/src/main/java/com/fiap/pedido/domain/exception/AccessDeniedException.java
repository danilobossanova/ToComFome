package com.fiap.pedido.domain.exception;

/**
 * Excecao lancada quando o acesso a um recurso e negado.
 *
 * @author Danilo Fernando
 */
public class AccessDeniedException extends DomainException {

    /**
     * Cria uma nova excecao de acesso negado.
     *
     * @param message mensagem descritiva
     */
    public AccessDeniedException(String message) {
        super(message);
    }
}
