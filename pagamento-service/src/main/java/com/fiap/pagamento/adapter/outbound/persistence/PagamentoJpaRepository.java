package com.fiap.pagamento.adapter.outbound.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio JPA para a entidade {@link PagamentoJpaEntity}.
 *
 * @author Danilo Fernando
 */
public interface PagamentoJpaRepository extends JpaRepository<PagamentoJpaEntity, UUID> {

    /**
     * Busca pagamento pelo identificador do pedido.
     *
     * @param pedidoId identificador do pedido
     * @return pagamento encontrado ou vazio
     */
    Optional<PagamentoJpaEntity> findByPedidoId(UUID pedidoId);

    /**
     * Busca todos os pagamentos com determinado status.
     *
     * @param status status do pagamento
     * @return lista de pagamentos
     */
    List<PagamentoJpaEntity> findByStatus(String status);

    /**
     * Verifica se ja existe pagamento para o pedido informado.
     *
     * @param pedidoId identificador do pedido
     * @return true se ja existe
     */
    boolean existsByPedidoId(UUID pedidoId);
}
