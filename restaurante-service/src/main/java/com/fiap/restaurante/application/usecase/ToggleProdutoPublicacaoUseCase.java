package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.port.input.ToggleProdutoPublicacaoPort;
import com.fiap.restaurante.application.port.output.ProdutoRepositoryPort;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Produto;
import com.fiap.restaurante.domain.entity.Restaurante;
import com.fiap.restaurante.domain.exception.AccessDeniedException;
import com.fiap.restaurante.domain.exception.ProdutoNotFoundException;
import com.fiap.restaurante.domain.exception.RestauranteNotFoundException;

import java.util.UUID;

/**
 * Caso de uso para publicar ou despublicar um produto no cardapio.
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class ToggleProdutoPublicacaoUseCase implements ToggleProdutoPublicacaoPort {

    private final ProdutoRepositoryPort produtoRepository;
    private final RestauranteRepositoryPort restauranteRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param produtoRepository     porta de persistencia de produtos
     * @param restauranteRepository porta de persistencia de restaurantes
     */
    public ToggleProdutoPublicacaoUseCase(ProdutoRepositoryPort produtoRepository,
                                          RestauranteRepositoryPort restauranteRepository) {
        this.produtoRepository = produtoRepository;
        this.restauranteRepository = restauranteRepository;
    }

    /**
     * Executa a publicacao ou despublicacao de um produto.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoId     identificador do produto
     * @param publicar      {@code true} para publicar, {@code false} para despublicar
     * @param donoId        identificador do dono (extraido do JWT)
     * @return dados do produto atualizado
     * @throws RestauranteNotFoundException se o restaurante nao for encontrado
     * @throws ProdutoNotFoundException     se o produto nao for encontrado
     * @throws AccessDeniedException        se o dono nao for o proprietario
     */
    @Override
    public ProdutoResponse execute(UUID restauranteId, UUID produtoId, boolean publicar, UUID donoId) {
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new RestauranteNotFoundException(restauranteId));

        validarPropriedade(restaurante, donoId);

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ProdutoNotFoundException(produtoId));

        if (publicar) {
            produto.publicar();
        }
        if (!publicar) {
            produto.despublicar();
        }

        Produto salvo = produtoRepository.save(produto);
        return toResponse(salvo);
    }

    private void validarPropriedade(Restaurante restaurante, UUID donoId) {
        if (!restaurante.pertenceAoDono(donoId)) {
            throw new AccessDeniedException("Voce nao tem permissao para alterar produtos deste restaurante");
        }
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
