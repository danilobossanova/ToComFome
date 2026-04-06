package com.fiap.pedido.domain.entity;

import com.fiap.pedido.domain.exception.DomainException;
import com.fiap.pedido.domain.exception.InvalidStatusTransitionException;
import com.fiap.pedido.domain.valueobject.StatusPedido;
import com.fiap.pedido.domain.valueobject.UuidV7;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Aggregate Root que representa um pedido no sistema.
 *
 * <p>O pedido e criado com status AGUARDANDO_CONFIRMACAO e possui transicoes
 * de estado controladas por metodos de negocio.</p>
 *
 * @author Danilo Fernando
 */
public class Pedido {

    private final UUID id;
    private final UUID clienteId;
    private final UUID restauranteId;
    private final List<ItemPedido> itens;
    private StatusPedido status;
    private BigDecimal valorTotal;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Cria um novo pedido com validacoes de negocio.
     *
     * @param clienteId     identificador do cliente
     * @param restauranteId identificador do restaurante
     * @param itens         lista de itens do pedido (nao pode ser vazia)
     * @throws DomainException se clienteId, restauranteId forem nulos ou itens estiver vazio
     */
    public Pedido(UUID clienteId, UUID restauranteId, List<ItemPedido> itens) {
        this(UuidV7.generate(), clienteId, restauranteId, itens,
                StatusPedido.AGUARDANDO_CONFIRMACAO, BigDecimal.ZERO,
                LocalDateTime.now(), LocalDateTime.now());
        calcularValorTotal();
    }

    /**
     * Reconstroi um pedido a partir de dados persistidos.
     *
     * @param id            identificador do pedido
     * @param clienteId     identificador do cliente
     * @param restauranteId identificador do restaurante
     * @param itens         lista de itens
     * @param status        status atual
     * @param valorTotal    valor total
     * @param createdAt     data de criacao
     * @param updatedAt     data de atualizacao
     */
    public Pedido(UUID id, UUID clienteId, UUID restauranteId, List<ItemPedido> itens,
                  StatusPedido status, BigDecimal valorTotal,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        validar(clienteId, restauranteId, itens);
        this.id = id;
        this.clienteId = clienteId;
        this.restauranteId = restauranteId;
        this.itens = itens;
        this.status = status;
        this.valorTotal = valorTotal;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Calcula o valor total do pedido somando os subtotais de todos os itens.
     */
    public void calcularValorTotal() {
        this.valorTotal = itens.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Confirma o pedido, transicionando de AGUARDANDO_CONFIRMACAO para CONFIRMADO.
     *
     * @throws InvalidStatusTransitionException se o status atual nao for AGUARDANDO_CONFIRMACAO
     */
    public void confirmar() {
        if (this.status != StatusPedido.AGUARDANDO_CONFIRMACAO) {
            throw new InvalidStatusTransitionException(this.status.name(), StatusPedido.CONFIRMADO.name());
        }
        this.status = StatusPedido.CONFIRMADO;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Marca o pedido como pago, transicionando de CONFIRMADO para PAGO.
     *
     * @throws InvalidStatusTransitionException se o status atual nao for CONFIRMADO
     */
    public void marcarComoPago() {
        if (this.status != StatusPedido.CONFIRMADO) {
            throw new InvalidStatusTransitionException(this.status.name(), StatusPedido.PAGO.name());
        }
        this.status = StatusPedido.PAGO;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Marca o pedido como pendente de pagamento (fallback de resiliencia).
     *
     * @throws InvalidStatusTransitionException se o status atual nao for CONFIRMADO
     */
    public void marcarComoPendentePagamento() {
        if (this.status != StatusPedido.CONFIRMADO) {
            throw new InvalidStatusTransitionException(this.status.name(), StatusPedido.PENDENTE_PAGAMENTO.name());
        }
        this.status = StatusPedido.PENDENTE_PAGAMENTO;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Verifica se o pedido pertence ao cliente informado.
     *
     * @param clienteId identificador do cliente
     * @return {@code true} se o pedido pertence ao cliente
     */
    public boolean pertenceAoCliente(UUID clienteId) {
        return this.clienteId.equals(clienteId);
    }

    /** @return identificador do pedido */
    public UUID getId() {
        return id;
    }

    /** @return identificador do cliente */
    public UUID getClienteId() {
        return clienteId;
    }

    /** @return identificador do restaurante */
    public UUID getRestauranteId() {
        return restauranteId;
    }

    /** @return lista imutavel de itens do pedido */
    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    /** @return status atual do pedido */
    public StatusPedido getStatus() {
        return status;
    }

    /** @return valor total do pedido */
    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    /** @return data de criacao do pedido */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @return data da ultima atualizacao do pedido */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    private void validar(UUID clienteId, UUID restauranteId, List<ItemPedido> itens) {
        if (clienteId == null) {
            throw new DomainException("ClienteId e obrigatorio");
        }
        if (restauranteId == null) {
            throw new DomainException("RestauranteId e obrigatorio");
        }
        if (itens == null || itens.isEmpty()) {
            throw new DomainException("Pedido deve conter ao menos um item");
        }
    }
}
