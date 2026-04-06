package com.fiap.restaurante.adapter.inbound.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO de requisicao para atualizacao de produto com validacoes de Bean Validation.
 *
 * @author Danilo Fernando
 *
 * @param nome      novo nome do produto
 * @param descricao nova descricao do produto
 * @param preco     novo preco do produto
 * @param imagemUrl nova URL da imagem do produto
 */
public record UpdateProdutoRequest(

        @NotBlank(message = "Nome e obrigatorio")
        String nome,

        String descricao,

        @NotNull(message = "Preco e obrigatorio")
        @DecimalMin(value = "0.01", message = "Preco deve ser maior que zero")
        BigDecimal preco,

        String imagemUrl
) {
}
