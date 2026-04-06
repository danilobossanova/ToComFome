package com.fiap.restaurante.application.port.input;

import java.util.UUID;

/**
 * Porta de entrada para o caso de uso de exclusao logica de produto.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface DeleteProdutoPort {

    /**
     * Executa a exclusao logica (soft delete) de um produto.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoId     identificador do produto
     * @param donoId        identificador do dono do restaurante (extraido do JWT)
     */
    void execute(UUID restauranteId, UUID produtoId, UUID donoId);
}
