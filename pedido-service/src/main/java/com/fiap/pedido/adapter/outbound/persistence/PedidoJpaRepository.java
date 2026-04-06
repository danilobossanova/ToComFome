package com.fiap.pedido.adapter.outbound.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repositorio JPA para a entidade de pedidos.
 *
 * @author Danilo Fernando
 */
public interface PedidoJpaRepository extends JpaRepository<PedidoJpaEntity, UUID> {

    /**
     * Busca pedidos por clienteId com paginacao.
     *
     * @param clienteId identificador do cliente
     * @param pageable  informacoes de paginacao
     * @return pagina de pedidos do cliente
     */
    Page<PedidoJpaEntity> findByClienteId(UUID clienteId, Pageable pageable);

    /**
     * Conta o total de pedidos de um cliente.
     *
     * @param clienteId identificador do cliente
     * @return total de pedidos
     */
    long countByClienteId(UUID clienteId);
}
