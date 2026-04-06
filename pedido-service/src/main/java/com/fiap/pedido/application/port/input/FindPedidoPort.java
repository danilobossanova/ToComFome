package com.fiap.pedido.application.port.input;

import com.fiap.pedido.application.dto.PageResponse;
import com.fiap.pedido.application.dto.PedidoResponse;

import java.util.UUID;

/**
 * Porta de entrada para consulta de pedidos.
 *
 * @author Danilo Fernando
 */
public interface FindPedidoPort {

    /**
     * Busca um pedido por ID, verificando se pertence ao cliente.
     *
     * @param pedidoId  identificador do pedido
     * @param clienteId identificador do cliente autenticado
     * @return resposta com dados do pedido
     */
    PedidoResponse findById(UUID pedidoId, UUID clienteId);

    /**
     * Busca pedidos de um cliente especifico com paginacao.
     *
     * @param clienteId identificador do cliente
     * @param page      numero da pagina
     * @param size      tamanho da pagina
     * @return pagina de pedidos do cliente
     */
    PageResponse<PedidoResponse> findByClienteId(UUID clienteId, int page, int size);

    /**
     * Busca todos os pedidos com paginacao (acesso administrativo).
     *
     * @param page numero da pagina
     * @param size tamanho da pagina
     * @return pagina de pedidos
     */
    PageResponse<PedidoResponse> findAll(int page, int size);
}
