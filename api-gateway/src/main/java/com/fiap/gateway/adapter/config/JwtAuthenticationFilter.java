package com.fiap.gateway.adapter.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Global JWT authentication filter for Spring Cloud Gateway.
 * <p>
 * Intercepts every request, checks whether the route is public (no token required),
 * and for protected routes validates the JWT Bearer token in the Authorization header.
 * On successful validation the filter propagates {@code X-User-Id} and {@code X-User-Role}
 * headers downstream so that individual micro-services can apply authorization logic
 * without needing to re-parse the token.
 *
 * @author Danilo Fernando
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private static final String BEARER_PREFIX = "Bearer ";

    /**
     * Path patterns that are accessible without a valid JWT token.
     */
    private static final List<PathRule> PUBLIC_PATHS = List.of(
            new PathRule(HttpMethod.POST, "/auth/register"),
            new PathRule(HttpMethod.POST, "/auth/login"),
            new PathRule(null, "/actuator/health"),
            new PathRule(null, "/swagger-ui/**"),
            new PathRule(null, "/api-docs/**"),
            new PathRule(null, "/v3/api-docs/**"),
            new PathRule(null, "/openapi.yml")
    );

    /**
     * GET requests to /restaurantes/** are public (cardapio consultation).
     */
    private static final PathRule PUBLIC_RESTAURANTES = new PathRule(HttpMethod.GET, "/restaurantes/**");

    private final SecretKey secretKey;

    public JwtAuthenticationFilter(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // Skip filter for public endpoints
        if (isPublicPath(path, method)) {
            log.debug("Public path accessed: {} {}", method, path);
            return chain.filter(exchange);
        }

        // Extract Authorization header
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.warn("Missing or invalid Authorization header for {} {}", method, path);
            return unauthorized(exchange);
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String userId = claims.getSubject();
            String role = claims.get("role", String.class);

            log.debug("JWT validated for user {} with role {} on {} {}", userId, role, method, path);

            // Propagate user information to downstream services via headers
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Id", userId)
                    .header("X-User-Role", role)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (Exception e) {
            log.warn("JWT validation failed for {} {}: {}", method, path, e.getMessage());
            return unauthorized(exchange);
        }
    }

    @Override
    public int getOrder() {
        return -1;
    }

    // ---------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------

    private boolean isPublicPath(String path, HttpMethod method) {
        // GET /restaurantes/** is public (cardapio)
        if (HttpMethod.GET.equals(method) && pathMatches(path, PUBLIC_RESTAURANTES.pattern())) {
            return true;
        }

        for (PathRule rule : PUBLIC_PATHS) {
            if (rule.method() != null && !rule.method().equals(method)) {
                continue;
            }
            if (pathMatches(path, rule.pattern())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Simple path matching that supports trailing {@code /**} wildcards.
     */
    private boolean pathMatches(String requestPath, String pattern) {
        if (pattern.endsWith("/**")) {
            String prefix = pattern.substring(0, pattern.length() - 3);
            return requestPath.equals(prefix) || requestPath.startsWith(prefix + "/");
        }
        return requestPath.equals(pattern);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    /**
     * Internal record to pair an optional HTTP method with a path pattern.
     * A {@code null} method means "any method".
     */
    private record PathRule(HttpMethod method, String pattern) {
    }
}
