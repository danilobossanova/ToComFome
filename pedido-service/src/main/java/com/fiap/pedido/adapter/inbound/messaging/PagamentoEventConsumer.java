package com.fiap.pedido.adapter.inbound.messaging;

import com.fiap.pedido.application.port.input.UpdatePedidoStatusPort;
import com.fiap.pedido.domain.valueobject.StatusPedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * Consumidor de eventos de pagamento via Kafka.
 *
 * <p>Processa eventos dos topicos {@code pagamento.aprovado} e
 * {@code pagamento.pendente}, atualizando o status do pedido de forma idempotente.</p>
 *
 * @author Danilo Fernando
 */
@Component
public class PagamentoEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PagamentoEventConsumer.class);

    private final UpdatePedidoStatusPort updatePedidoStatusPort;

    /**
     * Cria uma nova instancia do consumidor.
     *
     * @param updatePedidoStatusPort porta de atualizacao de status
     */
    public PagamentoEventConsumer(UpdatePedidoStatusPort updatePedidoStatusPort) {
        this.updatePedidoStatusPort = updatePedidoStatusPort;
    }

    /**
     * Processa evento de pagamento aprovado.
     *
     * @param event dados do evento
     */
    @KafkaListener(topics = "pagamento.aprovado", groupId = "pedido-service")
    public void handlePagamentoAprovado(Map<String, Object> event) {
        log.info("Evento pagamento.aprovado recebido: {}", event);

        UUID pedidoId = extractPedidoId(event);
        if (pedidoId == null) {
            log.warn("Evento pagamento.aprovado sem pedidoId valido: {}", event);
            return;
        }

        updatePedidoStatusPort.execute(pedidoId, StatusPedido.PAGO.name());
        log.info("Pedido {} atualizado para PAGO", pedidoId);
    }

    /**
     * Processa evento de pagamento pendente (fallback).
     *
     * @param event dados do evento
     */
    @KafkaListener(topics = "pagamento.pendente", groupId = "pedido-service")
    public void handlePagamentoPendente(Map<String, Object> event) {
        log.info("Evento pagamento.pendente recebido: {}", event);

        UUID pedidoId = extractPedidoId(event);
        if (pedidoId == null) {
            log.warn("Evento pagamento.pendente sem pedidoId valido: {}", event);
            return;
        }

        updatePedidoStatusPort.execute(pedidoId, StatusPedido.PENDENTE_PAGAMENTO.name());
        log.info("Pedido {} atualizado para PENDENTE_PAGAMENTO", pedidoId);
    }

    private UUID extractPedidoId(Map<String, Object> event) {
        Object pedidoIdObj = event.get("pedidoId");
        if (pedidoIdObj == null) {
            return null;
        }
        try {
            return UUID.fromString(pedidoIdObj.toString());
        } catch (IllegalArgumentException e) {
            log.error("pedidoId invalido no evento: {}", pedidoIdObj);
            return null;
        }
    }
}
