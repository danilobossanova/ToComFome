package com.fiap.pedido.application.usecase;

import com.fiap.pedido.application.port.input.UpdatePedidoStatusPort;
import com.fiap.pedido.application.port.output.PedidoRepositoryPort;
import com.fiap.pedido.domain.entity.Pedido;
import com.fiap.pedido.domain.exception.PedidoNotFoundException;
import com.fiap.pedido.domain.valueobject.StatusPedido;

import java.util.UUID;

/**
 * Caso de uso para atualizacao de status de pedidos via eventos Kafka.
 *
 * <p>Processa eventos de pagamento aprovado e pendente, atualizando
 * o status do pedido de forma idempotente.</p>
 *
 * @author Danilo Fernando
 */
public class UpdatePedidoStatusUseCase implements UpdatePedidoStatusPort {

    private final PedidoRepositoryPort pedidoRepository;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param pedidoRepository porta de repositorio de pedidos
     */
    public UpdatePedidoStatusUseCase(PedidoRepositoryPort pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void execute(UUID pedidoId, String novoStatus) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new PedidoNotFoundException(pedidoId));

        StatusPedido statusAlvo = StatusPedido.valueOf(novoStatus);

        if (pedido.getStatus() == statusAlvo) {
            return; // idempotente
        }

        if (statusAlvo == StatusPedido.PAGO) {
            pedido.marcarComoPago();
        }

        if (statusAlvo == StatusPedido.PENDENTE_PAGAMENTO) {
            pedido.marcarComoPendentePagamento();
        }

        pedidoRepository.save(pedido);
    }
}
