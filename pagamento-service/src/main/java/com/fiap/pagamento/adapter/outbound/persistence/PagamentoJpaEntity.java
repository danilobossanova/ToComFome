package com.fiap.pagamento.adapter.outbound.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA que mapeia a tabela {@code pagamentos}.
 *
 * @author Danilo Fernando
 */
@Entity
@Table(name = "pagamentos")
@EntityListeners(AuditingEntityListener.class)
public class PagamentoJpaEntity {

    @Id
    private UUID id;

    @Column(name = "pedido_id", nullable = false, unique = true)
    private UUID pedidoId;

    @Column(nullable = false)
    private BigDecimal valor;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private int tentativas;

    @Column(name = "motivo_falha")
    private String motivoFalha;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /** Construtor padrao exigido pelo JPA. */
    protected PagamentoJpaEntity() {
    }

    /** @return identificador do pagamento */
    public UUID getId() {
        return id;
    }

    /** @param id identificador do pagamento */
    public void setId(UUID id) {
        this.id = id;
    }

    /** @return identificador do pedido */
    public UUID getPedidoId() {
        return pedidoId;
    }

    /** @param pedidoId identificador do pedido */
    public void setPedidoId(UUID pedidoId) {
        this.pedidoId = pedidoId;
    }

    /** @return valor do pagamento */
    public BigDecimal getValor() {
        return valor;
    }

    /** @param valor valor do pagamento */
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    /** @return status do pagamento */
    public String getStatus() {
        return status;
    }

    /** @param status status do pagamento */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @return numero de tentativas */
    public int getTentativas() {
        return tentativas;
    }

    /** @param tentativas numero de tentativas */
    public void setTentativas(int tentativas) {
        this.tentativas = tentativas;
    }

    /** @return motivo da falha */
    public String getMotivoFalha() {
        return motivoFalha;
    }

    /** @param motivoFalha motivo da falha */
    public void setMotivoFalha(String motivoFalha) {
        this.motivoFalha = motivoFalha;
    }

    /** @return data de criacao */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @param createdAt data de criacao */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** @return data de atualizacao */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** @param updatedAt data de atualizacao */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
