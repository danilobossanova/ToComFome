package com.fiap.pagamento.domain.valueobject;

/**
 * Enum que representa os possiveis status de um pagamento.
 *
 * @author Danilo Fernando
 */
public enum StatusPagamento {

    /** Pagamento aguardando processamento. */
    PENDENTE,

    /** Pagamento aprovado com sucesso. */
    APROVADO,

    /** Pagamento rejeitado apos exceder tentativas. */
    REJEITADO
}
