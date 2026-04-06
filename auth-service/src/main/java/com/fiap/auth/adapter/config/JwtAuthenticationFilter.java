package com.fiap.auth.adapter.config;

import com.fiap.auth.application.port.output.TokenProviderPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Filtro de autenticacao JWT que intercepta requisicoes HTTP
 * e configura o contexto de seguranca do Spring Security.
 *
 * <p>Padrao utilizado: Filter (Chain of Responsibility), Adapter (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final TokenProviderPort tokenProvider;

    /**
     * Cria uma nova instancia do filtro.
     *
     * @param tokenProvider porta de validacao de tokens
     */
    public JwtAuthenticationFilter(TokenProviderPort tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    /**
     * Intercepta a requisicao, extrai e valida o token JWT,
     * e configura o contexto de seguranca.
     *
     * @param request     requisicao HTTP
     * @param response    resposta HTTP
     * @param filterChain cadeia de filtros
     * @throws ServletException em caso de erro no servlet
     * @throws IOException      em caso de erro de I/O
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = extractToken(request);

        if (token != null && tokenProvider.isTokenValid(token)) {
            UUID userId = tokenProvider.extractUserId(token);
            String role = tokenProvider.extractRole(token);

            List<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + role)
            );

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId.toString(), null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(AUTHORIZATION_HEADER);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return header.substring(BEARER_PREFIX.length());
    }
}
