package com.fiap.pedido.adapter.outbound.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA que mapeia a tabela {@code itens_pedido}.
 *
 * @author Danilo Fernando
 */
@Entity
@Table(name = "itens_pedido")
public class ItemPedidoJpaEntity {

    @Id
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoJpaEntity pedido;

    @Column(name = "produto_id", nullable = false)
    private UUID produtoId;

    @Column(name = "nome_produto", nullable = false)
    private String nomeProduto;

    @Column(nullable = false)
    private int quantidade;

    @Column(name = "preco_unitario", nullable = false)
    private BigDecimal precoUnitario;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Construtor padrao exigido pelo JPA. */
    protected ItemPedidoJpaEntity() {
    }

    /** Preenche data de criacao antes de persistir. */
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    /** @return identificador do item */
    public UUID getId() {
        return id;
    }

    /** @param id identificador do item */
    public void setId(UUID id) {
        this.id = id;
    }

    /** @return pedido associado */
    public PedidoJpaEntity getPedido() {
        return pedido;
    }

    /** @param pedido pedido associado */
    public void setPedido(PedidoJpaEntity pedido) {
        this.pedido = pedido;
    }

    /** @return identificador do produto */
    public UUID getProdutoId() {
        return produtoId;
    }

    /** @param produtoId identificador do produto */
    public void setProdutoId(UUID produtoId) {
        this.produtoId = produtoId;
    }

    /** @return nome do produto */
    public String getNomeProduto() {
        return nomeProduto;
    }

    /** @param nomeProduto nome do produto */
    public void setNomeProduto(String nomeProduto) {
        this.nomeProduto = nomeProduto;
    }

    /** @return quantidade solicitada */
    public int getQuantidade() {
        return quantidade;
    }

    /** @param quantidade quantidade solicitada */
    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    /** @return preco unitario */
    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    /** @param precoUnitario preco unitario */
    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    /** @return data de criacao */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @param createdAt data de criacao */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
