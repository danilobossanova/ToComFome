package com.fiap.pedido.adapter.outbound.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entidade JPA que mapeia a tabela {@code pedidos}.
 *
 * @author Danilo Fernando
 */
@Entity
@Table(name = "pedidos")
@EntityListeners(AuditingEntityListener.class)
public class PedidoJpaEntity {

    @Id
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "restaurante_id", nullable = false)
    private UUID restauranteId;

    @Column(nullable = false)
    private String status;

    @Column(name = "valor_total", nullable = false)
    private BigDecimal valorTotal;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ItemPedidoJpaEntity> itens = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /** Construtor padrao exigido pelo JPA. */
    protected PedidoJpaEntity() {
    }

    /** @return identificador do pedido */
    public UUID getId() {
        return id;
    }

    /** @param id identificador do pedido */
    public void setId(UUID id) {
        this.id = id;
    }

    /** @return identificador do cliente */
    public UUID getClienteId() {
        return clienteId;
    }

    /** @param clienteId identificador do cliente */
    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    /** @return identificador do restaurante */
    public UUID getRestauranteId() {
        return restauranteId;
    }

    /** @param restauranteId identificador do restaurante */
    public void setRestauranteId(UUID restauranteId) {
        this.restauranteId = restauranteId;
    }

    /** @return status do pedido */
    public String getStatus() {
        return status;
    }

    /** @param status status do pedido */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @return valor total */
    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    /** @param valorTotal valor total */
    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    /** @return lista de itens */
    public List<ItemPedidoJpaEntity> getItens() {
        return itens;
    }

    /** @param itens lista de itens */
    public void setItens(List<ItemPedidoJpaEntity> itens) {
        this.itens = itens;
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
