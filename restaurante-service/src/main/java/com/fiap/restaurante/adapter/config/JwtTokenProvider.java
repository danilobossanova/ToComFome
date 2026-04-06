package com.fiap.restaurante.adapter.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Provedor de tokens JWT para validacao e extracao de dados.
 *
 * <p>Este componente apenas valida tokens e extrai informacoes (userId, role).
 * A geracao de tokens e responsabilidade do auth-service.</p>
 *
 * <p>Padrao utilizado: Adapter (Hexagonal Architecture), Strategy (Token Validation).</p>
 *
 * @author Danilo Fernando
 */
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;

    /**
     * Cria uma nova instancia do provedor de tokens.
     *
     * @param secret segredo para validacao do token (mesmo do auth-service)
     */
    public JwtTokenProvider(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(padSecret(secret).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Extrai o identificador do usuario (subject) do token JWT.
     *
     * @param token token JWT
     * @return UUID do usuario
     */
    public UUID extractUserId(String token) {
        Claims claims = extractClaims(token);
        return UUID.fromString(claims.getSubject());
    }

    /**
     * Extrai o papel (role) do usuario do token JWT.
     *
     * @param token token JWT
     * @return role do usuario
     */
    public String extractRole(String token) {
        Claims claims = extractClaims(token);
        return claims.get("role", String.class);
    }

    /**
     * Verifica se o token JWT e valido.
     *
     * @param token token JWT
     * @return {@code true} se o token for valido
     */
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
