package com.fiap.pedido.application.usecase;

import com.fiap.pedido.application.dto.ItemEventData;
import com.fiap.pedido.application.dto.ItemPedidoResponse;
import com.fiap.pedido.application.dto.PedidoCriadoEvent;
import com.fiap.pedido.application.dto.PedidoResponse;
import com.fiap.pedido.application.port.input.ConfirmPedidoPort;
import com.fiap.pedido.application.port.output.PedidoEventPublisherPort;
import com.fiap.pedido.application.port.output.PedidoRepositoryPort;
import com.fiap.pedido.domain.entity.Pedido;
import com.fiap.pedido.domain.exception.AccessDeniedException;
import com.fiap.pedido.domain.exception.PedidoNotFoundException;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso para confirmacao de pedidos.
 *
 * <p>Valida a propriedade do pedido, realiza a confirmacao e publica
 * o evento de pedido criado para processamento pelo pagamento-service.</p>
 *
 * @author Danilo Fernando
 */
public class ConfirmPedidoUseCase implements ConfirmPedidoPort {

    private final PedidoRepositoryPort pedidoRepository;
    private final PedidoEventPublisherPort eventPublisher;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param pedidoRepository porta de repositorio de pedidos
     * @param eventPublisher   porta de publicacao de eventos
     */
    public ConfirmPedidoUseCase(PedidoRepositoryPort pedidoRepository,
                                PedidoEventPublisherPort eventPublisher) {
        this.pedidoRepository = pedidoRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PedidoResponse execute(UUID pedidoId, UUID clienteId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new PedidoNotFoundException(pedidoId));

        if (!pedido.pertenceAoCliente(clienteId)) {
            throw new AccessDeniedException("Pedido nao pertence ao cliente autenticado");
        }

        pedido.confirmar();
        Pedido saved = pedidoRepository.save(pedido);

        publishEvent(saved);

        return toResponse(saved);
    }

    private void publishEvent(Pedido pedido) {
        List<ItemEventData> itensEvent = pedido.getItens().stream()
                .map(item -> new ItemEventData(
                        item.getProdutoId(),
                        item.getNomeProduto(),
                        item.getQuantidade(),
                        item.getPrecoUnitario()
                ))
                .toList();

        PedidoCriadoEvent event = new PedidoCriadoEvent(
                pedido.getId(),
                pedido.getClienteId(),
                pedido.getRestauranteId(),
                pedido.getValorTotal(),
                itensEvent
        );

        eventPublisher.publishPedidoCriado(event);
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
