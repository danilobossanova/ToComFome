package com.fiap.pagamento.domain.exception;

/**
 * Excecao base para erros de dominio do pagamento-service.
 *
 * @author Danilo Fernando
 */
public class DomainException extends RuntimeException {

    /**
     * Cria uma nova excecao de dominio com a mensagem informada.
     *
     * @param message mensagem descritiva do erro
     */
    public DomainException(String message) {
        super(message);
    }
}
