package com.fiap.restaurante.domain.exception;

/**
 * Excecao base para violacoes de regras de dominio.
 *
 * <p>Padrao utilizado: Domain Exception (DDD).</p>
 *
 * @author Danilo Fernando
 */
public class DomainException extends RuntimeException {

    /**
     * Cria uma nova excecao de dominio com a mensagem informada.
     *
     * @param message mensagem descritiva da violacao
     */
    public DomainException(String message) {
        super(message);
    }

    /**
     * Cria uma nova excecao de dominio com mensagem e causa.
     *
     * @param message mensagem descritiva da violacao
     * @param cause   causa original da excecao
     */
    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
