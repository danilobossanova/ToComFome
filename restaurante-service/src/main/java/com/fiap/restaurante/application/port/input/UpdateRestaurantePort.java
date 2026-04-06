package com.fiap.restaurante.application.port.input;

import com.fiap.restaurante.application.dto.RestauranteResponse;
import com.fiap.restaurante.application.dto.UpdateRestauranteCommand;

import java.util.UUID;

/**
 * Porta de entrada para o caso de uso de atualizacao de restaurante.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface UpdateRestaurantePort {

    /**
     * Executa a atualizacao de um restaurante existente.
     *
     * @param id      identificador do restaurante
     * @param command comando contendo os novos dados
     * @param donoId  identificador do dono do restaurante (extraido do JWT)
     * @return dados do restaurante atualizado
     */
    RestauranteResponse execute(UUID id, UpdateRestauranteCommand command, UUID donoId);
}
