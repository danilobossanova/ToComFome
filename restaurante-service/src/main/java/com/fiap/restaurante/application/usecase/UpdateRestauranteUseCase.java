package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.dto.RestauranteResponse;
import com.fiap.restaurante.application.dto.UpdateRestauranteCommand;
import com.fiap.restaurante.application.port.input.UpdateRestaurantePort;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Restaurante;
import com.fiap.restaurante.domain.exception.AccessDeniedException;
import com.fiap.restaurante.domain.exception.RestauranteNotFoundException;

import java.util.UUID;

/**
 * Caso de uso para atualizacao dos dados de um restaurante.
 *
 * <p>Valida que o dono autenticado e o proprietario do restaurante.</p>
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class UpdateRestauranteUseCase implements UpdateRestaurantePort {

    private final RestauranteRepositoryPort restauranteRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param restauranteRepository porta de persistencia de restaurantes
     */
    public UpdateRestauranteUseCase(RestauranteRepositoryPort restauranteRepository) {
        this.restauranteRepository = restauranteRepository;
    }

    /**
     * Executa a atualizacao de um restaurante existente.
     *
     * @param id      identificador do restaurante
     * @param command comando com os novos dados
     * @param donoId  identificador do dono (extraido do JWT)
     * @return dados do restaurante atualizado
     * @throws RestauranteNotFoundException se o restaurante nao for encontrado
     * @throws AccessDeniedException        se o dono nao for o proprietario
     */
    @Override
    public RestauranteResponse execute(UUID id, UpdateRestauranteCommand command, UUID donoId) {
        Restaurante restaurante = restauranteRepository.findById(id)
                .orElseThrow(() -> new RestauranteNotFoundException(id));

        validarPropriedade(restaurante, donoId);

        restaurante.atualizarDados(command.nome(), command.endereco(), command.telefone());

        Restaurante salvo = restauranteRepository.save(restaurante);
        return toResponse(salvo);
    }

    private void validarPropriedade(Restaurante restaurante, UUID donoId) {
        if (!restaurante.pertenceAoDono(donoId)) {
            throw new AccessDeniedException("Voce nao tem permissao para alterar este restaurante");
        }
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
