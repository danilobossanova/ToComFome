package com.fiap.restaurante.application.dto;

import java.math.BigDecimal;

/**
 * Comando para criacao de um novo produto.
 *
 * @author Danilo Fernando
 *
 * @param nome      nome do produto
 * @param descricao descricao do produto
 * @param preco     preco do produto
 * @param imagemUrl URL da imagem do produto
 */
public record CreateProdutoCommand(
        String nome,
        String descricao,
        BigDecimal preco,
        String imagemUrl
) {
}
