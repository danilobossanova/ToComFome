package com.fiap.pedido.application.dto;

import java.util.List;

/**
 * Resposta paginada generica.
 *
 * @param content       lista de elementos da pagina
 * @param page          numero da pagina atual
 * @param size          tamanho da pagina
 * @param totalElements total de elementos
 * @param totalPages    total de paginas
 * @param <T>           tipo do conteudo
 * @author Danilo Fernando
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
