package com.fiap.pedido.application.port.output;

import com.fiap.pedido.domain.entity.Pedido;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saida para persistencia de pedidos.
 *
 * @author Danilo Fernando
 */
public interface PedidoRepositoryPort {

    /**
     * Busca um pedido por identificador.
     *
     * @param id identificador do pedido
     * @return pedido encontrado ou vazio
     */
    Optional<Pedido> findById(UUID id);

    /**
     * Busca pedidos de um cliente com paginacao.
     *
     * @param clienteId identificador do cliente
     * @param page      numero da pagina
     * @param size      tamanho da pagina
     * @return lista de pedidos do cliente
     */
    List<Pedido> findByClienteId(UUID clienteId, int page, int size);

    /**
     * Busca todos os pedidos com paginacao.
     *
     * @param page numero da pagina
     * @param size tamanho da pagina
     * @return lista de pedidos
     */
    List<Pedido> findAll(int page, int size);

    /**
     * Salva um pedido (criacao ou atualizacao).
     *
     * @param pedido pedido a ser salvo
     * @return pedido salvo
     */
    Pedido save(Pedido pedido);

    /**
     * Conta o total de pedidos de um cliente.
     *
     * @param clienteId identificador do cliente
     * @return total de pedidos
     */
    long countByClienteId(UUID clienteId);

    /**
     * Conta o total de pedidos no sistema.
     *
     * @return total de pedidos
     */
    long countAll();
}
