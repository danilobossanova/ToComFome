package com.fiap.auth.domain.exception;

import java.util.UUID;

/**
 * Excecao lancada quando um usuario nao e encontrado.
 *
 * @author Danilo Fernando
 */
public class UserNotFoundException extends DomainException {

    /**
     * Cria uma nova excecao indicando que o usuario nao foi encontrado pelo id.
     *
     * @param id identificador do usuario
     */
    public UserNotFoundException(UUID id) {
        super("Usuario nao encontrado com id: " + id);
    }

    /**
     * Cria uma nova excecao indicando que o usuario nao foi encontrado pelo email.
     *
     * @param email email do usuario
     */
    public UserNotFoundException(String email) {
        super("Usuario nao encontrado com email: " + email);
    }
}
