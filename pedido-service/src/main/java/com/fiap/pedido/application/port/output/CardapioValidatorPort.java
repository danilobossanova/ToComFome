package com.fiap.pedido.application.port.output;

import com.fiap.pedido.application.dto.ProdutoInfo;

import java.util.List;
import java.util.UUID;

/**
 * Porta de saida para validacao de produtos no cardapio do restaurante.
 *
 * @author Danilo Fernando
 */
public interface CardapioValidatorPort {

    /**
     * Valida se os produtos existem no cardapio do restaurante.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoIds    lista de identificadores dos produtos
     * @return lista de informacoes dos produtos validados
     */
    List<ProdutoInfo> validateProdutos(UUID restauranteId, List<UUID> produtoIds);
}
