package com.fiap.restaurante.application.port.input;

import com.fiap.restaurante.application.dto.ProdutoResponse;

import java.util.UUID;

/**
 * Porta de entrada para o caso de uso de publicar/despublicar produto.
 *
 * <p>Padrao utilizado: Input Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface ToggleProdutoPublicacaoPort {

    /**
     * Executa a publicacao ou despublicacao de um produto.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoId     identificador do produto
     * @param publicar      {@code true} para publicar, {@code false} para despublicar
     * @param donoId        identificador do dono do restaurante (extraido do JWT)
     * @return dados do produto atualizado
     */
    ProdutoResponse execute(UUID restauranteId, UUID produtoId, boolean publicar, UUID donoId);
}
