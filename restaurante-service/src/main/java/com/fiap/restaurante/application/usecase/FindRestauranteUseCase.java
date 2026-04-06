package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.dto.RestauranteResponse;
import com.fiap.restaurante.application.port.input.FindRestaurantePort;
import com.fiap.restaurante.application.port.input.PageResponse;
import com.fiap.restaurante.application.port.output.PageResult;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Restaurante;
import com.fiap.restaurante.domain.exception.RestauranteNotFoundException;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso para consulta de restaurantes.
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class FindRestauranteUseCase implements FindRestaurantePort {

    private final RestauranteRepositoryPort restauranteRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param restauranteRepository porta de persistencia de restaurantes
     */
    public FindRestauranteUseCase(RestauranteRepositoryPort restauranteRepository) {
        this.restauranteRepository = restauranteRepository;
    }

    /**
     * Busca um restaurante por seu identificador.
     *
     * @param id identificador do restaurante
     * @return dados do restaurante encontrado
     * @throws RestauranteNotFoundException se o restaurante nao for encontrado
     */
    @Override
    public RestauranteResponse findById(UUID id) {
        Restaurante restaurante = restauranteRepository.findById(id)
                .orElseThrow(() -> new RestauranteNotFoundException(id));
        return toResponse(restaurante);
    }

    /**
     * Busca todos os restaurantes com paginacao.
     *
     * @param page numero da pagina
     * @param size tamanho da pagina
     * @return pagina de restaurantes
     */
    @Override
    public PageResponse<RestauranteResponse> findAll(int page, int size) {
        PageResult<Restaurante> resultado = restauranteRepository.findAll(page, size);

        List<RestauranteResponse> content = resultado.content().stream()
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

    private RestauranteResponse toResponse(Restaurante restaurante) {
        return new RestauranteResponse(
                restaurante.obterIdRestaurante(),
                restaurante.obterNome(),
                restaurante.obterEndereco(),
                restaurante.obterTelefone(),
                restaurante.obterDonoId(),
                restaurante.isAtivo(),
                restaurante.obterCreatedAt()
        );
    }
}
