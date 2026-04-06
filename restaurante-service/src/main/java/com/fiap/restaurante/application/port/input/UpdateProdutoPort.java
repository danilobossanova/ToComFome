package com.fiap.restaurante.application.port.input;

import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.dto.UpdateProdutoCommand;

import java.util.UUID;

/**
 * Porta de entrada para o caso de uso de atualizacao de produto.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface UpdateProdutoPort {

    /**
     * Executa a atualizacao de um produto existente.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoId     identificador do produto
     * @param command       comando contendo os novos dados
     * @param donoId        identificador do dono do restaurante (extraido do JWT)
     * @return dados do produto atualizado
     */
    ProdutoResponse execute(UUID restauranteId, UUID produtoId, UpdateProdutoCommand command, UUID donoId);
}
