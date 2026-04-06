package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.dto.UpdateProdutoCommand;
import com.fiap.restaurante.application.port.input.UpdateProdutoPort;
import com.fiap.restaurante.application.port.output.ProdutoRepositoryPort;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Produto;
import com.fiap.restaurante.domain.entity.Restaurante;
import com.fiap.restaurante.domain.exception.AccessDeniedException;
import com.fiap.restaurante.domain.exception.ProdutoNotFoundException;
import com.fiap.restaurante.domain.exception.RestauranteNotFoundException;

import java.util.UUID;

/**
 * Caso de uso para atualizacao dos dados de um produto.
 *
 * <p>Valida que o dono autenticado e o proprietario do restaurante
 * ao qual o produto pertence.</p>
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class UpdateProdutoUseCase implements UpdateProdutoPort {

    private final ProdutoRepositoryPort produtoRepository;
    private final RestauranteRepositoryPort restauranteRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param produtoRepository     porta de persistencia de produtos
     * @param restauranteRepository porta de persistencia de restaurantes
     */
    public UpdateProdutoUseCase(ProdutoRepositoryPort produtoRepository,
                                RestauranteRepositoryPort restauranteRepository) {
        this.produtoRepository = produtoRepository;
        this.restauranteRepository = restauranteRepository;
    }

    /**
     * Executa a atualizacao de um produto existente.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoId     identificador do produto
     * @param command       comando com os novos dados
     * @param donoId        identificador do dono (extraido do JWT)
     * @return dados do produto atualizado
     * @throws RestauranteNotFoundException se o restaurante nao for encontrado
     * @throws ProdutoNotFoundException     se o produto nao for encontrado
     * @throws AccessDeniedException        se o dono nao for o proprietario
     */
    @Override
    public ProdutoResponse execute(UUID restauranteId, UUID produtoId, UpdateProdutoCommand command, UUID donoId) {
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new RestauranteNotFoundException(restauranteId));

        validarPropriedade(restaurante, donoId);

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ProdutoNotFoundException(produtoId));

        produto.atualizarDados(command.nome(), command.descricao(), command.preco(), command.imagemUrl());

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
