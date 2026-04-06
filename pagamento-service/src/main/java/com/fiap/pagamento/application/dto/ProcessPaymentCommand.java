package com.fiap.pagamento.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Comando para processar um novo pagamento.
 *
 * @param pedidoId      identificador do pedido
 * @param clienteId     identificador do cliente
 * @param restauranteId identificador do restaurante
 * @param valorTotal    valor total a ser cobrado
 * @author Danilo Fernando
 */
public record ProcessPaymentCommand(
        UUID pedidoId,
        UUID clienteId,
        UUID restauranteId,
        BigDecimal valorTotal
) {
}
