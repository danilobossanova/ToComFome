package com.fiap.auth.application.port.output;

/**
 * Porta de saida para codificacao de senhas.
 *
 * <p>Padrao utilizado: Output Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface PasswordEncoderPort {

    /**
     * Codifica uma senha em texto plano.
     *
     * @param rawPassword senha em texto plano
     * @return senha codificada
     */
    String encode(String rawPassword);

    /**
     * Verifica se uma senha em texto plano corresponde a senha codificada.
     *
     * @param rawPassword     senha em texto plano
     * @param encodedPassword senha codificada
     * @return {@code true} se as senhas correspondem
     */
    boolean matches(String rawPassword, String encodedPassword);
}
