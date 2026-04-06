package com.fiap.pagamento.adapter.inbound.messaging;

import com.fiap.pagamento.application.dto.ProcessPaymentCommand;
import com.fiap.pagamento.application.port.input.ProcessPaymentPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * Consumidor Kafka que escuta o topico {@code pedido.criado}
 * e dispara o processamento de pagamento.
 *
 * @author Danilo Fernando
 */
@Component
public class PedidoCriadoConsumer {

    private static final Logger log = LoggerFactory.getLogger(PedidoCriadoConsumer.class);

    private final ProcessPaymentPort processPaymentPort;

    /**
     * Cria uma nova instancia do consumidor.
     *
     * @param processPaymentPort porta de processamento de pagamento
     */
    public PedidoCriadoConsumer(ProcessPaymentPort processPaymentPort) {
        this.processPaymentPort = processPaymentPort;
    }

    /**
     * Consome eventos do topico {@code pedido.criado} e processa o pagamento.
     *
     * @param event mapa com dados do evento de pedido criado
     */
    @KafkaListener(topics = "pedido.criado", groupId = "pagamento-service")
    public void consume(Map<String, Object> event) {
        log.info("Evento pedido.criado recebido: {}", event);

        try {
            UUID pedidoId = UUID.fromString(String.valueOf(event.get("pedidoId")));
            UUID clienteId = UUID.fromString(String.valueOf(event.get("clienteId")));
            UUID restauranteId = UUID.fromString(String.valueOf(event.get("restauranteId")));
            BigDecimal valorTotal = new BigDecimal(String.valueOf(event.get("valorTotal")));

            ProcessPaymentCommand command = new ProcessPaymentCommand(
                    pedidoId, clienteId, restauranteId, valorTotal
            );

            var response = processPaymentPort.execute(command);
            log.info("Pagamento processado com sucesso: pedidoId={}, status={}", pedidoId, response.status());
        } catch (Exception e) {
            log.error("Erro ao processar evento pedido.criado: {}", e.getMessage(), e);
        }
    }
}
