package com.fiap.pagamento.application.usecase;

import com.fiap.pagamento.application.dto.PagamentoAprovadoEvent;
import com.fiap.pagamento.application.dto.PagamentoPendenteEvent;
import com.fiap.pagamento.application.dto.PagamentoResponse;
import com.fiap.pagamento.application.dto.ProcessPaymentCommand;
import com.fiap.pagamento.application.port.input.ProcessPaymentPort;
import com.fiap.pagamento.application.port.output.PagamentoRepositoryPort;
import com.fiap.pagamento.application.port.output.PaymentEventPublisherPort;
import com.fiap.pagamento.application.port.output.PaymentGatewayPort;
import com.fiap.pagamento.domain.entity.Pagamento;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Caso de uso para processar um pagamento.
 *
 * <p>Implementa idempotencia verificando se ja existe pagamento para o pedido.
 * Em caso de sucesso no gateway externo, aprova o pagamento. Em caso de falha,
 * marca como pendente para reprocessamento posterior.</p>
 *
 * @author Danilo Fernando
 */
public class ProcessPaymentUseCase implements ProcessPaymentPort {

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
    public ProcessPaymentUseCase(PagamentoRepositoryPort pagamentoRepository,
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
    public PagamentoResponse execute(ProcessPaymentCommand command) {
        Optional<Pagamento> existente = pagamentoRepository.findByPedidoId(command.pedidoId());
        if (existente.isPresent()) {
            return toResponse(existente.get());
        }

        Pagamento pagamento = new Pagamento(command.pedidoId(), command.valorTotal());
        pagamento.incrementarTentativas();

        boolean aprovado = tentarProcessar(command);

        if (aprovado) {
            pagamento.aprovar();
            Pagamento salvo = pagamentoRepository.save(pagamento);
            eventPublisher.publishPagamentoAprovado(new PagamentoAprovadoEvent(
                    salvo.getPedidoId(),
                    salvo.getId(),
                    LocalDateTime.now()
            ));
            return toResponse(salvo);
        }

        pagamento.marcarComoPendente("Falha ao processar pagamento no servico externo");
        Pagamento salvo = pagamentoRepository.save(pagamento);
        eventPublisher.publishPagamentoPendente(new PagamentoPendenteEvent(
                salvo.getPedidoId(),
                salvo.getMotivoFalha(),
                LocalDateTime.now()
        ));
        return toResponse(salvo);
    }

    private boolean tentarProcessar(ProcessPaymentCommand command) {
        try {
            return paymentGateway.processPayment(command.pedidoId(), command.valorTotal());
        } catch (Exception e) {
            return false;
        }
    }

    private PagamentoResponse toResponse(Pagamento pagamento) {
        return new PagamentoResponse(
                pagamento.getId(),
                pagamento.getPedidoId(),
                pagamento.getValor(),
                pagamento.getStatus().name(),
                pagamento.getTentativas(),
                pagamento.getCreatedAt()
        );
    }
}
