package com.fiap.restaurante.application.port.input;

import com.fiap.restaurante.application.dto.RestauranteResponse;

import java.util.UUID;

/**
 * Porta de entrada para o caso de uso de consulta de restaurantes.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface FindRestaurantePort {

    /**
     * Busca um restaurante por seu identificador.
     *
     * @param id identificador do restaurante
     * @return dados do restaurante encontrado
     */
    RestauranteResponse findById(UUID id);

    /**
     * Busca todos os restaurantes com paginacao.
     *
     * @param page numero da pagina
     * @param size tamanho da pagina
     * @return pagina de restaurantes
     */
    PageResponse<RestauranteResponse> findAll(int page, int size);
}
