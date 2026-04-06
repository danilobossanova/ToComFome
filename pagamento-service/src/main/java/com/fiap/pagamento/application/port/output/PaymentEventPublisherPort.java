package com.fiap.pagamento.application.port.output;

import com.fiap.pagamento.application.dto.PagamentoAprovadoEvent;
import com.fiap.pagamento.application.dto.PagamentoPendenteEvent;

/**
 * Porta de saida para publicacao de eventos de pagamento.
 *
 * @author Danilo Fernando
 */
public interface PaymentEventPublisherPort {

    /**
     * Publica evento de pagamento aprovado.
     *
     * @param event evento de aprovacao
     */
    void publishPagamentoAprovado(PagamentoAprovadoEvent event);

    /**
     * Publica evento de pagamento pendente.
     *
     * @param event evento de pendencia
     */
    void publishPagamentoPendente(PagamentoPendenteEvent event);
}
