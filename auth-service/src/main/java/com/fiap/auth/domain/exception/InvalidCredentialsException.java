package com.fiap.auth.domain.exception;

/**
 * Excecao lancada quando as credenciais de autenticacao sao invalidas.
 *
 * @author Danilo Fernando
 */
public class InvalidCredentialsException extends DomainException {

    /**
     * Cria uma nova excecao de credenciais invalidas.
     */
    public InvalidCredentialsException() {
        super("Credenciais invalidas");
    }
}
