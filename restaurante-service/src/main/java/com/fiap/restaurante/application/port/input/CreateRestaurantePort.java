package com.fiap.restaurante.application.port.input;

import com.fiap.restaurante.application.dto.CreateRestauranteCommand;
import com.fiap.restaurante.application.dto.RestauranteResponse;

import java.util.UUID;

/**
 * Porta de entrada para o caso de uso de criacao de restaurante.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface CreateRestaurantePort {

    /**
     * Executa a criacao de um novo restaurante.
     *
     * @param command comando contendo os dados do restaurante
     * @param donoId  identificador do dono do restaurante (extraido do JWT)
     * @return dados do restaurante criado
     */
    RestauranteResponse execute(CreateRestauranteCommand command, UUID donoId);
}
