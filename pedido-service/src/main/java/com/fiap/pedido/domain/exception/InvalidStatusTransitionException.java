package com.fiap.pedido.domain.exception;

/**
 * Excecao lancada quando uma transicao de status invalida e tentada.
 *
 * @author Danilo Fernando
 */
public class InvalidStatusTransitionException extends DomainException {

    /**
     * Cria uma nova excecao de transicao de status invalida.
     *
     * @param statusAtual status atual do pedido
     * @param statusAlvo  status alvo da transicao
     */
    public InvalidStatusTransitionException(String statusAtual, String statusAlvo) {
        super("Transicao de status invalida: " + statusAtual + " -> " + statusAlvo);
    }
}
