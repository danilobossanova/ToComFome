package com.fiap.restaurante.application.port.output;

import java.util.List;

/**
 * DTO generico de resultado paginado para portas de saida, sem dependencia de Spring.
 *
 * <p>Padrao utilizado: DTO (Data Transfer Object).</p>
 *
 * @author Danilo Fernando
 *
 * @param content       lista de elementos da pagina
 * @param page          numero da pagina atual
 * @param size          tamanho da pagina
 * @param totalElements total de elementos
 * @param totalPages    total de paginas
 * @param <T>           tipo dos elementos
 */
public record PageResult<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
