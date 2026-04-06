package com.fiap.pagamento.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Evento emitido quando um pagamento fica pendente.
 *
 * @param pedidoId  identificador do pedido
 * @param motivo    motivo da pendencia
 * @param timestamp momento da pendencia
 * @author Danilo Fernando
 */
public record PagamentoPendenteEvent(
        UUID pedidoId,
        String motivo,
        LocalDateTime timestamp
) {
}
