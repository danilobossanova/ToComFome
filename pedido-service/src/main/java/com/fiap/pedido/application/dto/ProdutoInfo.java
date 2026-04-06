package com.fiap.pedido.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Informacoes de um produto retornadas pela validacao do cardapio.
 *
 * @param produtoId identificador do produto
 * @param nome      nome do produto
 * @param preco     preco do produto
 * @author Danilo Fernando
 */
public record ProdutoInfo(
        UUID produtoId,
        String nome,
        BigDecimal preco
) {
}
