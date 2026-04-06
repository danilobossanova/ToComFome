package com.fiap.pagamento.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Evento emitido quando um pagamento e aprovado.
 *
 * @param pedidoId    identificador do pedido
 * @param pagamentoId identificador do pagamento
 * @param timestamp   momento da aprovacao
 * @author Danilo Fernando
 */
public record PagamentoAprovadoEvent(
        UUID pedidoId,
        UUID pagamentoId,
        LocalDateTime timestamp
) {
}
