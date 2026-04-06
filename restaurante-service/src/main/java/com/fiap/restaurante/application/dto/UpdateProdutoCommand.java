package com.fiap.restaurante.application.dto;

import java.math.BigDecimal;

/**
 * Comando para atualizacao de um produto existente.
 *
 * @author Danilo Fernando
 *
 * @param nome      novo nome do produto
 * @param descricao nova descricao do produto
 * @param preco     novo preco do produto
 * @param imagemUrl nova URL da imagem do produto
 */
public record UpdateProdutoCommand(
        String nome,
        String descricao,
        BigDecimal preco,
        String imagemUrl
) {
}
