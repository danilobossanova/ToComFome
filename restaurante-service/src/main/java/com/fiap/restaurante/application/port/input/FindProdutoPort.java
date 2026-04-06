package com.fiap.restaurante.application.port.input;

import com.fiap.restaurante.application.dto.ProdutoResponse;

import java.util.UUID;

/**
 * Porta de entrada para o caso de uso de consulta de produtos.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface FindProdutoPort {

    /**
     * Busca um produto por seu identificador dentro de um restaurante.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoId     identificador do produto
     * @return dados do produto encontrado
     */
    ProdutoResponse findById(UUID restauranteId, UUID produtoId);

    /**
     * Busca todos os produtos de um restaurante com paginacao.
     *
     * @param restauranteId identificador do restaurante
     * @param page          numero da pagina
     * @param size          tamanho da pagina
     * @return pagina de produtos
     */
    PageResponse<ProdutoResponse> findByRestauranteId(UUID restauranteId, int page, int size);

    /**
     * Busca o cardapio (produtos publicados) de um restaurante com paginacao.
     *
     * @param restauranteId identificador do restaurante
     * @param page          numero da pagina
     * @param size          tamanho da pagina
     * @return pagina de produtos publicados
     */
    PageResponse<ProdutoResponse> findCardapio(UUID restauranteId, int page, int size);
}
