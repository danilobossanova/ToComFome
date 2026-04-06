package com.fiap.pagamento.domain.exception;

/**
 * Excecao lancada quando ocorre um erro no processamento do pagamento.
 *
 * @author Danilo Fernando
 */
public class PaymentProcessingException extends DomainException {

    /**
     * Cria uma nova excecao de processamento de pagamento.
     *
     * @param message mensagem descritiva do erro
     */
    public PaymentProcessingException(String message) {
        super(message);
    }
}
