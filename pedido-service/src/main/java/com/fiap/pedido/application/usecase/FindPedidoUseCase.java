package com.fiap.pedido.application.usecase;

import com.fiap.pedido.application.dto.ItemPedidoResponse;
import com.fiap.pedido.application.dto.PageResponse;
import com.fiap.pedido.application.dto.PedidoResponse;
import com.fiap.pedido.application.port.input.FindPedidoPort;
import com.fiap.pedido.application.port.output.PedidoRepositoryPort;
import com.fiap.pedido.domain.entity.Pedido;
import com.fiap.pedido.domain.exception.AccessDeniedException;
import com.fiap.pedido.domain.exception.PedidoNotFoundException;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso para consulta de pedidos.
 *
 * <p>Suporta busca por ID com verificacao de propriedade,
 * busca por cliente e listagem geral paginada.</p>
 *
 * @author Danilo Fernando
 */
public class FindPedidoUseCase implements FindPedidoPort {

    private final PedidoRepositoryPort pedidoRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param pedidoRepository porta de repositorio de pedidos
     */
    public FindPedidoUseCase(PedidoRepositoryPort pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PedidoResponse findById(UUID pedidoId, UUID clienteId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new PedidoNotFoundException(pedidoId));

        if (!pedido.pertenceAoCliente(clienteId)) {
            throw new AccessDeniedException("Pedido nao pertence ao cliente autenticado");
        }

        return toResponse(pedido);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PageResponse<PedidoResponse> findByClienteId(UUID clienteId, int page, int size) {
        List<PedidoResponse> pedidos = pedidoRepository.findByClienteId(clienteId, page, size).stream()
                .map(this::toResponse)
                .toList();

        long totalElements = pedidoRepository.countByClienteId(clienteId);
        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(pedidos, page, size, totalElements, totalPages);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PageResponse<PedidoResponse> findAll(int page, int size) {
        List<PedidoResponse> pedidos = pedidoRepository.findAll(page, size).stream()
                .map(this::toResponse)
                .toList();

        long totalElements = pedidoRepository.countAll();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new PageResponse<>(pedidos, page, size, totalElements, totalPages);
    }

    private PedidoResponse toResponse(Pedido pedido) {
        List<ItemPedidoResponse> itensResponse = pedido.getItens().stream()
                .map(item -> new ItemPedidoResponse(
                        item.getId(),
                        item.getProdutoId(),
                        item.getNomeProduto(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.calcularSubtotal()
                ))
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getClienteId(),
                pedido.getRestauranteId(),
                itensResponse,
                pedido.getStatus().name(),
                pedido.getValorTotal(),
                pedido.getCreatedAt()
        );
    }
}
