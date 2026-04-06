package com.fiap.auth.adapter.config;

import com.fiap.auth.application.port.output.TokenProviderPort;
import com.fiap.auth.domain.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Implementacao do provedor de tokens JWT utilizando a biblioteca jjwt.
 *
 * <p>Padrao utilizado: Adapter (Hexagonal Architecture), Strategy (Token Generation).</p>
 *
 * @author Danilo Fernando
 */
@Component
public class JwtTokenProvider implements TokenProviderPort {

    private final SecretKey secretKey;
    private final long expiration;

    /**
     * Cria uma nova instancia do provedor de tokens.
     *
     * @param secret     segredo para assinatura do token
     * @param expiration tempo de expiracao em milissegundos
     */
    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.expiration}") long expiration) {
        this.secretKey = Keys.hmacShaKeyFor(padSecret(secret).getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(user.obterIdUsuario().toString())
                .claim("email", user.obterEmail().valor())
                .claim("role", user.obterRole().name())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UUID extractUserId(String token) {
        Claims claims = extractClaims(token);
        return UUID.fromString(claims.getSubject());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String extractRole(String token) {
        Claims claims = extractClaims(token);
        return claims.get("role", String.class);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isTokenValid(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private String padSecret(String secret) {
        if (secret.length() >= 32) {
            return secret;
        }
        return String.format("%-32s", secret).replace(' ', '0');
    }
}
