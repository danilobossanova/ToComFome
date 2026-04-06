package com.fiap.restaurante.domain.exception;

/**
 * Excecao lancada quando o acesso a um recurso e negado.
 *
 * <p>Padrao utilizado: Domain Exception (DDD).</p>
 *
 * @author Danilo Fernando
 */
public class AccessDeniedException extends DomainException {

    /**
     * Cria uma nova excecao indicando acesso negado.
     *
     * @param message mensagem descritiva
     */
    public AccessDeniedException(String message) {
        super(message);
    }
}
