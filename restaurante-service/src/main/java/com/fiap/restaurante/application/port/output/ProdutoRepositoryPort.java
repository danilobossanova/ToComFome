package com.fiap.restaurante.application.port.output;

import com.fiap.restaurante.domain.entity.Produto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saida para persistencia de produtos.
 *
 * <p>Padrao utilizado: Output Port (Hexagonal Architecture), Repository (DDD).</p>
 *
 * @author Danilo Fernando
 */
public interface ProdutoRepositoryPort {

    /**
     * Busca um produto por seu identificador.
     *
     * @param id identificador do produto
     * @return produto encontrado ou vazio
     */
    Optional<Produto> findById(UUID id);

    /**
     * Busca todos os produtos de um restaurante com paginacao.
     *
     * @param restauranteId identificador do restaurante
     * @param page          numero da pagina
     * @param size          tamanho da pagina
     * @return resultado paginado de produtos
     */
    PageResult<Produto> findByRestauranteId(UUID restauranteId, int page, int size);

    /**
     * Busca os produtos publicados e ativos de um restaurante com paginacao.
     *
     * @param restauranteId identificador do restaurante
     * @param page          numero da pagina
     * @param size          tamanho da pagina
     * @return resultado paginado de produtos publicados
     */
    PageResult<Produto> findByRestauranteIdAndPublicadoTrueAndAtivoTrue(UUID restauranteId, int page, int size);

    /**
     * Persiste um produto.
     *
     * @param produto produto a ser salvo
     * @return produto salvo
     */
    Produto save(Produto produto);

    /**
     * Busca todos os produtos pelos identificadores informados.
     *
     * @param ids lista de identificadores
     * @return lista de produtos encontrados
     */
    List<Produto> findAllByIdIn(List<UUID> ids);
}
