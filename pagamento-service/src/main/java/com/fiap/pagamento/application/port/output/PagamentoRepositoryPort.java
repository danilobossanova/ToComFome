package com.fiap.pagamento.application.port.output;

import com.fiap.pagamento.domain.entity.Pagamento;
import com.fiap.pagamento.domain.valueobject.StatusPagamento;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saida para persistencia de pagamentos.
 *
 * @author Danilo Fernando
 */
public interface PagamentoRepositoryPort {

    /**
     * Busca um pagamento pelo identificador.
     *
     * @param id identificador do pagamento
     * @return pagamento encontrado ou vazio
     */
    Optional<Pagamento> findById(UUID id);

    /**
     * Busca um pagamento pelo identificador do pedido.
     *
     * @param pedidoId identificador do pedido
     * @return pagamento encontrado ou vazio
     */
    Optional<Pagamento> findByPedidoId(UUID pedidoId);

    /**
     * Busca todos os pagamentos com determinado status.
     *
     * @param status status do pagamento
     * @return lista de pagamentos
     */
    List<Pagamento> findByStatus(StatusPagamento status);

    /**
     * Salva ou atualiza um pagamento.
     *
     * @param pagamento pagamento a ser salvo
     * @return pagamento salvo
     */
    Pagamento save(Pagamento pagamento);

    /**
     * Verifica se ja existe um pagamento para o pedido informado.
     *
     * @param pedidoId identificador do pedido
     * @return true se ja existe pagamento para o pedido
     */
    boolean existsByPedidoId(UUID pedidoId);
}
