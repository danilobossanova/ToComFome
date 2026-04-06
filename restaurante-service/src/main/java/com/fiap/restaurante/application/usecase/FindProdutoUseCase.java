package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.port.input.FindProdutoPort;
import com.fiap.restaurante.application.port.input.PageResponse;
import com.fiap.restaurante.application.port.output.PageResult;
import com.fiap.restaurante.application.port.output.ProdutoRepositoryPort;
import com.fiap.restaurante.domain.entity.Produto;
import com.fiap.restaurante.domain.exception.ProdutoNotFoundException;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso para consulta de produtos.
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class FindProdutoUseCase implements FindProdutoPort {

    private final ProdutoRepositoryPort produtoRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param produtoRepository porta de persistencia de produtos
     */
    public FindProdutoUseCase(ProdutoRepositoryPort produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    /**
     * Busca um produto por seu identificador dentro de um restaurante.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoId     identificador do produto
     * @return dados do produto encontrado
     * @throws ProdutoNotFoundException se o produto nao for encontrado
     */
    @Override
    public ProdutoResponse findById(UUID restauranteId, UUID produtoId) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ProdutoNotFoundException(produtoId));
        return toResponse(produto);
    }

    /**
     * Busca todos os produtos de um restaurante com paginacao.
     *
     * @param restauranteId identificador do restaurante
     * @param page          numero da pagina
     * @param size          tamanho da pagina
     * @return pagina de produtos
     */
    @Override
    public PageResponse<ProdutoResponse> findByRestauranteId(UUID restauranteId, int page, int size) {
        PageResult<Produto> resultado = produtoRepository.findByRestauranteId(restauranteId, page, size);
        return toPageResponse(resultado);
    }

    /**
     * Busca o cardapio (produtos publicados e ativos) de um restaurante.
     *
     * @param restauranteId identificador do restaurante
     * @param page          numero da pagina
     * @param size          tamanho da pagina
     * @return pagina de produtos publicados
     */
    @Override
    public PageResponse<ProdutoResponse> findCardapio(UUID restauranteId, int page, int size) {
        PageResult<Produto> resultado = produtoRepository.findByRestauranteIdAndPublicadoTrueAndAtivoTrue(
                restauranteId, page, size);
        return toPageResponse(resultado);
    }

    private PageResponse<ProdutoResponse> toPageResponse(PageResult<Produto> resultado) {
        List<ProdutoResponse> content = resultado.content().stream()
                .map(this::toResponse)
                .toList();

        return new PageResponse<>(
                content,
                resultado.page(),
                resultado.size(),
                resultado.totalElements(),
                resultado.totalPages()
        );
    }

    private ProdutoResponse toResponse(Produto produto) {
        return new ProdutoResponse(
                produto.obterId(),
                produto.obterNome(),
                produto.obterDescricao(),
                produto.obterPreco(),
                produto.obterImagemUrl(),
                produto.obterRestauranteId(),
                produto.isPublicado(),
                produto.isAtivo(),
                produto.obterCreatedAt()
        );
    }
}
