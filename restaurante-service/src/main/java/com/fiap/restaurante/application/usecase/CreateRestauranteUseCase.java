package com.fiap.restaurante.application.usecase;

import com.fiap.restaurante.application.dto.CreateRestauranteCommand;
import com.fiap.restaurante.application.dto.RestauranteResponse;
import com.fiap.restaurante.application.port.input.CreateRestaurantePort;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Restaurante;
import com.fiap.restaurante.domain.exception.DomainException;
import com.fiap.restaurante.domain.valueobject.UuidV7;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Caso de uso para criacao de um novo restaurante no sistema.
 *
 * <p>Valida que o dono nao possui outro restaurante antes de criar.</p>
 *
 * <p>Padrao utilizado: Use Case / Application Service (Clean Architecture).</p>
 *
 * @author Danilo Fernando
 */
public class CreateRestauranteUseCase implements CreateRestaurantePort {

    private final RestauranteRepositoryPort restauranteRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param restauranteRepository porta de persistencia de restaurantes
     */
    public CreateRestauranteUseCase(RestauranteRepositoryPort restauranteRepository) {
        this.restauranteRepository = restauranteRepository;
    }

    /**
     * Executa a criacao de um novo restaurante.
     *
     * <p>Fluxo:
     * <ol>
     *   <li>Verifica se o dono ja possui um restaurante</li>
     *   <li>Cria a entidade Restaurante com UUID v7</li>
     *   <li>Persiste e retorna o RestauranteResponse</li>
     * </ol></p>
     *
     * @param command comando com os dados do restaurante
     * @param donoId  identificador do dono (extraido do JWT)
     * @return dados do restaurante criado
     * @throws DomainException se o dono ja possuir um restaurante
     */
    @Override
    public RestauranteResponse execute(CreateRestauranteCommand command, UUID donoId) {
        validarDonoSemRestaurante(donoId);

        LocalDateTime agora = LocalDateTime.now();

        Restaurante restaurante = new Restaurante(
                UuidV7.generate(),
                command.nome(),
                command.endereco(),
                command.telefone(),
                donoId,
                true,
                agora,
                agora
        );

        Restaurante salvo = restauranteRepository.save(restaurante);
        return toResponse(salvo);
    }

    private void validarDonoSemRestaurante(UUID donoId) {
        if (restauranteRepository.findByDonoId(donoId).isPresent()) {
            throw new DomainException("Dono ja possui um restaurante cadastrado");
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
