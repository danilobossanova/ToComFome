package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.port.input.DeleteProdutoPort;
import com.fiap.restaurante.application.port.output.ProdutoRepositoryPort;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Produto;
import com.fiap.restaurante.domain.entity.Restaurante;
import com.fiap.restaurante.domain.exception.AccessDeniedException;
import com.fiap.restaurante.domain.exception.ProdutoNotFoundException;
import com.fiap.restaurante.domain.exception.RestauranteNotFoundException;

import java.util.UUID;

/**
 * Caso de uso para exclusao logica (soft delete) de um produto.
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class DeleteProdutoUseCase implements DeleteProdutoPort {

    private final ProdutoRepositoryPort produtoRepository;
    private final RestauranteRepositoryPort restauranteRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param produtoRepository     porta de persistencia de produtos
     * @param restauranteRepository porta de persistencia de restaurantes
     */
    public DeleteProdutoUseCase(ProdutoRepositoryPort produtoRepository,
                                RestauranteRepositoryPort restauranteRepository) {
        this.produtoRepository = produtoRepository;
        this.restauranteRepository = restauranteRepository;
    }

    /**
     * Executa a exclusao logica de um produto.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoId     identificador do produto
     * @param donoId        identificador do dono (extraido do JWT)
     * @throws RestauranteNotFoundException se o restaurante nao for encontrado
     * @throws ProdutoNotFoundException     se o produto nao for encontrado
     * @throws AccessDeniedException        se o dono nao for o proprietario
     */
    @Override
    public void execute(UUID restauranteId, UUID produtoId, UUID donoId) {
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new RestauranteNotFoundException(restauranteId));

        validarPropriedade(restaurante, donoId);

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ProdutoNotFoundException(produtoId));

        produto.desativar();
        produtoRepository.save(produto);
    }

    private void validarPropriedade(Restaurante restaurante, UUID donoId) {
        if (!restaurante.pertenceAoDono(donoId)) {
            throw new AccessDeniedException("Voce nao tem permissao para excluir produtos deste restaurante");
        }
    }
}
