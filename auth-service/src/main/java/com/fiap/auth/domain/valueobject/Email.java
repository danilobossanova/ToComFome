package com.fiap.auth.domain.valueobject;

import com.fiap.auth.domain.exception.DomainException;

import java.util.regex.Pattern;

/**
 * Value Object que representa um endereco de email validado.
 *
 * <p>Padrao utilizado: Value Object (DDD).</p>
 *
 * @author Danilo Fernando
 */
public record Email(String valor) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * Cria um novo Email validando o formato.
     *
     * @param valor endereco de email
     * @throws DomainException se o formato do email for invalido
     */
    public Email {
        if (valor == null || valor.isBlank()) {
            throw new DomainException("Email nao pode ser vazio");
        }
        if (!EMAIL_PATTERN.matcher(valor).matches()) {
            throw new DomainException("Formato de email invalido: " + valor);
        }
    }
}
