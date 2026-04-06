package com.fiap.pagamento.adapter.config;

import com.fiap.pagamento.application.port.input.ReprocessPendingPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Configuracao do agendador para reprocessamento periodico de pagamentos pendentes.
 *
 * <p>Executa a cada 30 segundos a verificacao e reprocessamento
 * de pagamentos com status PENDENTE.</p>
 *
 * @author Danilo Fernando
 */
@Configuration
@EnableScheduling
public class SchedulerConfig {

    private static final Logger log = LoggerFactory.getLogger(SchedulerConfig.class);

    private final ReprocessPendingPort reprocessPendingPort;

    /**
     * Cria uma nova instancia da configuracao do agendador.
     *
     * @param reprocessPendingPort porta de reprocessamento de pagamentos pendentes
     */
    public SchedulerConfig(ReprocessPendingPort reprocessPendingPort) {
        this.reprocessPendingPort = reprocessPendingPort;
    }

    /**
     * Executa o reprocessamento de pagamentos pendentes a cada 30 segundos.
     */
    @Scheduled(fixedDelay = 30000)
    public void reprocessarPagamentosPendentes() {
        log.debug("Iniciando reprocessamento de pagamentos pendentes...");
        reprocessPendingPort.execute();
        log.debug("Reprocessamento de pagamentos pendentes finalizado.");
    }
}
