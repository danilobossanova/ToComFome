package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.dto.CreateProdutoCommand;
import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.port.input.CreateProdutoPort;
import com.fiap.restaurante.application.port.output.ProdutoRepositoryPort;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Produto;
import com.fiap.restaurante.domain.entity.Restaurante;
import com.fiap.restaurante.domain.exception.AccessDeniedException;
import com.fiap.restaurante.domain.exception.RestauranteNotFoundException;
import com.fiap.restaurante.domain.valueobject.UuidV7;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Caso de uso para criacao de um novo produto em um restaurante.
 *
 * <p>Valida que o restaurante existe e pertence ao dono autenticado.</p>
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class CreateProdutoUseCase implements CreateProdutoPort {

    private final ProdutoRepositoryPort produtoRepository;
    private final RestauranteRepositoryPort restauranteRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param produtoRepository     porta de persistencia de produtos
     * @param restauranteRepository porta de persistencia de restaurantes
     */
    public CreateProdutoUseCase(ProdutoRepositoryPort produtoRepository,
                                RestauranteRepositoryPort restauranteRepository) {
        this.produtoRepository = produtoRepository;
        this.restauranteRepository = restauranteRepository;
    }

    /**
     * Executa a criacao de um novo produto.
     *
     * <p>Fluxo:
     * <ol>
     *   <li>Busca o restaurante e valida existencia</li>
     *   <li>Valida que o dono e o proprietario do restaurante</li>
     *   <li>Cria a entidade Produto com UUID v7</li>
     *   <li>Persiste e retorna o ProdutoResponse</li>
     * </ol></p>
     *
     * @param restauranteId identificador do restaurante
     * @param command       comando com os dados do produto
     * @param donoId        identificador do dono (extraido do JWT)
     * @return dados do produto criado
     * @throws RestauranteNotFoundException se o restaurante nao for encontrado
     * @throws AccessDeniedException        se o dono nao for o proprietario
     */
    @Override
    public ProdutoResponse execute(UUID restauranteId, CreateProdutoCommand command, UUID donoId) {
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new RestauranteNotFoundException(restauranteId));

        validarPropriedade(restaurante, donoId);

        LocalDateTime agora = LocalDateTime.now();

        Produto produto = new Produto(
                UuidV7.generate(),
                command.nome(),
                command.descricao(),
                command.preco(),
                command.imagemUrl(),
                restauranteId,
                false,
                true,
                agora,
                agora
        );

        Produto salvo = produtoRepository.save(produto);
        return toResponse(salvo);
    }

    private void validarPropriedade(Restaurante restaurante, UUID donoId) {
        if (!restaurante.pertenceAoDono(donoId)) {
            throw new AccessDeniedException("Voce nao tem permissao para gerenciar produtos deste restaurante");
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
