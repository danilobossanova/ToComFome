package com.fiap.pagamento.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO de resposta com dados do pagamento.
 *
 * @param id         identificador do pagamento
 * @param pedidoId   identificador do pedido
 * @param valor      valor do pagamento
 * @param status     status atual do pagamento
 * @param tentativas numero de tentativas de processamento
 * @param createdAt  data de criacao
 * @author Danilo Fernando
 */
public record PagamentoResponse(
        UUID id,
        UUID pedidoId,
        BigDecimal valor,
        String status,
        int tentativas,
        LocalDateTime createdAt
) {
}
