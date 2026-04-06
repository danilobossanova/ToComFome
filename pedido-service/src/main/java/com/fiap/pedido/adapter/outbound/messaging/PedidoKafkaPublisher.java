package com.fiap.pedido.adapter.outbound.messaging;

import com.fiap.pedido.application.dto.PedidoCriadoEvent;
import com.fiap.pedido.application.port.output.PedidoEventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Adaptador de saida para publicacao de eventos de pedido via Kafka.
 *
 * <p>Publica no topico {@code pedido.criado} usando o pedidoId como chave
 * para garantir ordenacao por pedido.</p>
 *
 * @author Danilo Fernando
 */
@Component
public class PedidoKafkaPublisher implements PedidoEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(PedidoKafkaPublisher.class);
    private static final String TOPIC_PEDIDO_CRIADO = "pedido.criado";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Cria uma nova instancia do publisher.
     *
     * @param kafkaTemplate template Kafka para envio de mensagens
     */
    public PedidoKafkaPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void publishPedidoCriado(PedidoCriadoEvent event) {
        log.info("Publicando evento pedido.criado para pedidoId={}", event.pedidoId());
        kafkaTemplate.send(TOPIC_PEDIDO_CRIADO, event.pedidoId().toString(), event);
        log.debug("Evento pedido.criado publicado com sucesso para pedidoId={}", event.pedidoId());
    }
}
