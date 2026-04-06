package com.fiap.pagamento.application.usecase;

import com.fiap.pagamento.application.dto.PagamentoAprovadoEvent;
import com.fiap.pagamento.application.port.input.ReprocessPendingPort;
import com.fiap.pagamento.application.port.output.PagamentoRepositoryPort;
import com.fiap.pagamento.application.port.output.PaymentEventPublisherPort;
import com.fiap.pagamento.application.port.output.PaymentGatewayPort;
import com.fiap.pagamento.domain.entity.Pagamento;
import com.fiap.pagamento.domain.valueobject.StatusPagamento;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Caso de uso para reprocessar pagamentos pendentes.
 *
 * <p>Busca todos os pagamentos com status PENDENTE e tenta processa-los
 * novamente no gateway externo. Em caso de sucesso, aprova e publica evento.
 * Em caso de falha, incrementa tentativas e mantem como pendente.</p>
 *
 * @author Danilo Fernando
 */
public class ReprocessPendingUseCase implements ReprocessPendingPort {

    private final PagamentoRepositoryPort pagamentoRepository;
    private final PaymentGatewayPort paymentGateway;
    private final PaymentEventPublisherPort eventPublisher;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param pagamentoRepository repositorio de pagamentos
     * @param paymentGateway      gateway de pagamento externo
     * @param eventPublisher      publicador de eventos
     */
    public ReprocessPendingUseCase(PagamentoRepositoryPort pagamentoRepository,
                                    PaymentGatewayPort paymentGateway,
                                    PaymentEventPublisherPort eventPublisher) {
        this.pagamentoRepository = pagamentoRepository;
        this.paymentGateway = paymentGateway;
        this.eventPublisher = eventPublisher;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void execute() {
        List<Pagamento> pendentes = pagamentoRepository.findByStatus(StatusPagamento.PENDENTE);
        pendentes.forEach(this::reprocessar);
    }

    private void reprocessar(Pagamento pagamento) {
        pagamento.incrementarTentativas();

        boolean aprovado = tentarProcessar(pagamento);

        if (aprovado) {
            pagamento.aprovar();
            pagamentoRepository.save(pagamento);
            eventPublisher.publishPagamentoAprovado(new PagamentoAprovadoEvent(
                    pagamento.getPedidoId(),
                    pagamento.getId(),
                    LocalDateTime.now()
            ));
            return;
        }

        pagamentoRepository.save(pagamento);
    }

    private boolean tentarProcessar(Pagamento pagamento) {
        try {
            return paymentGateway.processPayment(pagamento.getPedidoId(), pagamento.getValor());
        } catch (Exception e) {
            return false;
        }
    }
}
