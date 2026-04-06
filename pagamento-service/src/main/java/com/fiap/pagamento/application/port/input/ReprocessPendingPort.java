package com.fiap.pagamento.application.port.input;

/**
 * Porta de entrada para reprocessar pagamentos pendentes.
 *
 * @author Danilo Fernando
 */
public interface ReprocessPendingPort {

    /**
     * Reprocessa todos os pagamentos com status PENDENTE.
     */
    void execute();
}
