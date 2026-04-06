package com.fiap.pagamento.adapter.outbound.messaging;

import com.fiap.pagamento.application.dto.PagamentoAprovadoEvent;
import com.fiap.pagamento.application.dto.PagamentoPendenteEvent;
import com.fiap.pagamento.application.port.output.PaymentEventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Adaptador de saida para publicacao de eventos de pagamento via Kafka.
 *
 * <p>Publica nos topicos {@code pagamento.aprovado} e {@code pagamento.pendente}
 * usando o pedidoId como chave para garantir ordenacao por pedido.</p>
 *
 * @author Danilo Fernando
 */
@Component
public class PaymentKafkaPublisher implements PaymentEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(PaymentKafkaPublisher.class);
    private static final String TOPIC_PAGAMENTO_APROVADO = "pagamento.aprovado";
    private static final String TOPIC_PAGAMENTO_PENDENTE = "pagamento.pendente";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Cria uma nova instancia do publisher.
     *
     * @param kafkaTemplate template Kafka para envio de mensagens
     */
    public PaymentKafkaPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void publishPagamentoAprovado(PagamentoAprovadoEvent event) {
        log.info("Publicando evento pagamento.aprovado para pedidoId={}", event.pedidoId());
        kafkaTemplate.send(TOPIC_PAGAMENTO_APROVADO, event.pedidoId().toString(), event);
        log.debug("Evento pagamento.aprovado publicado com sucesso para pedidoId={}", event.pedidoId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void publishPagamentoPendente(PagamentoPendenteEvent event) {
        log.info("Publicando evento pagamento.pendente para pedidoId={}", event.pedidoId());
        kafkaTemplate.send(TOPIC_PAGAMENTO_PENDENTE, event.pedidoId().toString(), event);
        log.debug("Evento pagamento.pendente publicado com sucesso para pedidoId={}", event.pedidoId());
    }
}
