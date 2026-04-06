package com.fiap.pedido.domain.valueobject;

/**
 * Enum que representa os possiveis status de um pedido.
 *
 * <p>Transicoes validas:
 * <ul>
 *   <li>AGUARDANDO_CONFIRMACAO -> CONFIRMADO</li>
 *   <li>CONFIRMADO -> PAGO</li>
 *   <li>CONFIRMADO -> PENDENTE_PAGAMENTO</li>
 * </ul>
 * </p>
 *
 * @author Danilo Fernando
 */
public enum StatusPedido {

    /** Pedido criado, aguardando confirmacao do cliente. */
    AGUARDANDO_CONFIRMACAO,

    /** Pedido confirmado pelo cliente. */
    CONFIRMADO,

    /** Pagamento aprovado com sucesso. */
    PAGO,

    /** Pagamento pendente (fallback de resiliencia). */
    PENDENTE_PAGAMENTO
}
