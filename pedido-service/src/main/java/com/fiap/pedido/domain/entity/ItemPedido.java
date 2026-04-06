package com.fiap.pedido.domain.entity;

import com.fiap.pedido.domain.exception.DomainException;
import com.fiap.pedido.domain.valueobject.UuidV7;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Entidade de dominio que representa um item dentro de um pedido.
 *
 * <p>Cada item possui referencia ao produto, quantidade e preco unitario.
 * Validacoes de negocio sao realizadas no construtor.</p>
 *
 * @author Danilo Fernando
 */
public class ItemPedido {

    private final UUID id;
    private final UUID produtoId;
    private final String nomeProduto;
    private final int quantidade;
    private final BigDecimal precoUnitario;

    /**
     * Cria um novo item de pedido com validacoes de negocio.
     *
     * @param produtoId     identificador do produto
     * @param nomeProduto   nome do produto
     * @param quantidade    quantidade solicitada (deve ser maior que zero)
     * @param precoUnitario preco unitario do produto (deve ser maior que zero)
     * @throws DomainException se quantidade ou preco forem invalidos
     */
    public ItemPedido(UUID produtoId, String nomeProduto, int quantidade, BigDecimal precoUnitario) {
        this(UuidV7.generate(), produtoId, nomeProduto, quantidade, precoUnitario);
    }

    /**
     * Reconstroi um item de pedido a partir de dados persistidos.
     *
     * @param id            identificador do item
     * @param produtoId     identificador do produto
     * @param nomeProduto   nome do produto
     * @param quantidade    quantidade solicitada
     * @param precoUnitario preco unitario do produto
     * @throws DomainException se quantidade ou preco forem invalidos
     */
    public ItemPedido(UUID id, UUID produtoId, String nomeProduto, int quantidade, BigDecimal precoUnitario) {
        validar(quantidade, precoUnitario);
        this.id = id;
        this.produtoId = produtoId;
        this.nomeProduto = nomeProduto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    /**
     * Calcula o subtotal deste item (quantidade * precoUnitario).
     *
     * @return subtotal do item
     */
    public BigDecimal calcularSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    /** @return identificador do item */
    public UUID getId() {
        return id;
    }

    /** @return identificador do produto */
    public UUID getProdutoId() {
        return produtoId;
    }

    /** @return nome do produto */
    public String getNomeProduto() {
        return nomeProduto;
    }

    /** @return quantidade solicitada */
    public int getQuantidade() {
        return quantidade;
    }

    /** @return preco unitario do produto */
    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    private void validar(int quantidade, BigDecimal precoUnitario) {
        if (quantidade <= 0) {
            throw new DomainException("Quantidade deve ser maior que zero");
        }
        if (precoUnitario == null || precoUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("Preco unitario deve ser maior que zero");
        }
    }
}
