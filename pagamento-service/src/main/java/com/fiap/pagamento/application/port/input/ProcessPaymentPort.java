package com.fiap.pagamento.application.port.input;

import com.fiap.pagamento.application.dto.PagamentoResponse;
import com.fiap.pagamento.application.dto.ProcessPaymentCommand;

/**
 * Porta de entrada para processar um pagamento.
 *
 * @author Danilo Fernando
 */
public interface ProcessPaymentPort {

    /**
     * Processa um pagamento a partir do comando recebido.
     *
     * @param command comando com dados do pagamento
     * @return resposta com dados do pagamento processado
     */
    PagamentoResponse execute(ProcessPaymentCommand command);
}
