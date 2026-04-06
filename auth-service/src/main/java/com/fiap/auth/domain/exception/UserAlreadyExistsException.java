package com.fiap.auth.domain.exception;

/**
 * Excecao lancada quando ja existe um usuario com o email informado.
 *
 * @author Danilo Fernando
 */
public class UserAlreadyExistsException extends DomainException {

    /**
     * Cria uma nova excecao indicando que o email ja esta cadastrado.
     *
     * @param email email duplicado
     */
    public UserAlreadyExistsException(String email) {
        super("Ja existe um usuario cadastrado com o email: " + email);
    }
}
