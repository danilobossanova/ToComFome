package com.fiap.restaurante.application.port.input;

import com.fiap.restaurante.application.dto.CreateProdutoCommand;
import com.fiap.restaurante.application.dto.ProdutoResponse;

import java.util.UUID;

/**
 * Porta de entrada para o caso de uso de criacao de produto.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface CreateProdutoPort {

    /**
     * Executa a criacao de um novo produto no restaurante.
     *
     * @param restauranteId identificador do restaurante
     * @param command       comando contendo os dados do produto
     * @param donoId        identificador do dono do restaurante (extraido do JWT)
     * @return dados do produto criado
     */
    ProdutoResponse execute(UUID restauranteId, CreateProdutoCommand command, UUID donoId);
}
