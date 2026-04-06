package com.fiap.pagamento.domain.entity;

import com.fiap.pagamento.domain.exception.DomainException;
import com.fiap.pagamento.domain.valueobject.StatusPagamento;
import com.fiap.pagamento.domain.valueobject.UuidV7;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidade de dominio que representa um pagamento.
 *
 * <p>Gerencia o ciclo de vida do pagamento desde a criacao ate
 * a aprovacao ou rejeicao.</p>
 *
 * @author Danilo Fernando
 */
public class Pagamento {

    private final UUID id;
    private final UUID pedidoId;
    private final BigDecimal valor;
    private StatusPagamento status;
    private int tentativas;
    private String motivoFalha;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Cria um novo pagamento para um pedido.
     *
     * @param pedidoId identificador do pedido
     * @param valor    valor do pagamento
     * @throws DomainException se pedidoId for nulo ou valor menor ou igual a zero
     */
    public Pagamento(UUID pedidoId, BigDecimal valor) {
        if (pedidoId == null) {
            throw new DomainException("pedidoId nao pode ser nulo");
        }
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("valor deve ser maior que zero");
        }
        this.id = UuidV7.generate();
        this.pedidoId = pedidoId;
        this.valor = valor;
        this.status = StatusPagamento.PENDENTE;
        this.tentativas = 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Reconstroi um pagamento existente a partir da persistencia.
     *
     * @param id          identificador do pagamento
     * @param pedidoId    identificador do pedido
     * @param valor       valor do pagamento
     * @param status      status atual
     * @param tentativas  numero de tentativas
     * @param motivoFalha motivo da falha (pode ser nulo)
     * @param createdAt   data de criacao
     * @param updatedAt   data de atualizacao
     */
    public Pagamento(UUID id, UUID pedidoId, BigDecimal valor, StatusPagamento status,
                     int tentativas, String motivoFalha, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.pedidoId = pedidoId;
        this.valor = valor;
        this.status = status;
        this.tentativas = tentativas;
        this.motivoFalha = motivoFalha;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Marca o pagamento como aprovado.
     */
    public void aprovar() {
        this.status = StatusPagamento.APROVADO;
        this.motivoFalha = null;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Marca o pagamento como pendente com um motivo de falha.
     *
     * @param motivo descricao do motivo da falha
     */
    public void marcarComoPendente(String motivo) {
        this.status = StatusPagamento.PENDENTE;
        this.motivoFalha = motivo;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Incrementa o contador de tentativas de processamento.
     */
    public void incrementarTentativas() {
        this.tentativas++;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Verifica se o pagamento esta pendente.
     *
     * @return true se o status for PENDENTE
     */
    public boolean isPendente() {
        return StatusPagamento.PENDENTE.equals(this.status);
    }

    /**
     * Verifica se o pagamento esta aprovado.
     *
     * @return true se o status for APROVADO
     */
    public boolean isAprovado() {
        return StatusPagamento.APROVADO.equals(this.status);
    }

    /** @return identificador do pagamento */
    public UUID getId() {
        return id;
    }

    /** @return identificador do pedido */
    public UUID getPedidoId() {
        return pedidoId;
    }

    /** @return valor do pagamento */
    public BigDecimal getValor() {
        return valor;
    }

    /** @return status atual do pagamento */
    public StatusPagamento getStatus() {
        return status;
    }

    /** @return numero de tentativas de processamento */
    public int getTentativas() {
        return tentativas;
    }

    /** @return motivo da falha no processamento */
    public String getMotivoFalha() {
        return motivoFalha;
    }

    /** @return data de criacao */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @return data de atualizacao */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pagamento pagamento = (Pagamento) o;
        return Objects.equals(id, pagamento.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
