package com.fiap.pagamento.application.port.output;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Porta de saida para comunicacao com o servico externo de pagamento.
 *
 * @author Danilo Fernando
 */
public interface PaymentGatewayPort {

    /**
     * Processa um pagamento no servico externo.
     *
     * @param pedidoId identificador do pedido
     * @param valor    valor a ser cobrado
     * @return true se o pagamento foi aprovado, false caso contrario
     */
    boolean processPayment(UUID pedidoId, BigDecimal valor);
}
