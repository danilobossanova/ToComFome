package com.fiap.auth.adapter.config;

import com.fiap.auth.application.port.output.PasswordEncoderPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Adaptador que implementa a porta de codificacao de senhas
 * utilizando BCrypt do Spring Security.
 *
 * <p>Padrao utilizado: Adapter (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
@Component
public class PasswordEncoderAdapter implements PasswordEncoderPort {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * {@inheritDoc}
     */
    @Override
    public String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}
