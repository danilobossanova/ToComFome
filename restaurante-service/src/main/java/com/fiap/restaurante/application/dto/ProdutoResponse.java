package com.fiap.restaurante.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de resposta contendo os dados do produto.
 *
 * @author Danilo Fernando
 *
 * @param id             identificador unico
 * @param nome           nome do produto
 * @param descricao      descricao do produto
 * @param preco          preco do produto
 * @param imagemUrl      URL da imagem do produto
 * @param restauranteId  identificador do restaurante
 * @param publicado      indica se o produto esta publicado no cardapio
 * @param ativo          indica se o produto esta ativo
 * @param createdAt      data de criacao
 */
public record ProdutoResponse(
        UUID id,
        String nome,
        String descricao,
        BigDecimal preco,
        String imagemUrl,
        UUID restauranteId,
        boolean publicado,
        boolean ativo,
        LocalDateTime createdAt
) {
}
