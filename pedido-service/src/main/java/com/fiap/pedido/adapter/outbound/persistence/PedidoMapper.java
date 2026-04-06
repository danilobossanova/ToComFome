package com.fiap.pedido.adapter.outbound.persistence;

import com.fiap.pedido.domain.entity.ItemPedido;
import com.fiap.pedido.domain.entity.Pedido;
import com.fiap.pedido.domain.valueobject.StatusPedido;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapper MapStruct para conversao entre entidades de dominio e JPA.
 *
 * @author Danilo Fernando
 */
@Mapper(componentModel = "spring")
public interface PedidoMapper {

    /**
     * Converte entidade JPA de pedido para dominio.
     *
     * @param entity entidade JPA
     * @return entidade de dominio
     */
    default Pedido toDomain(PedidoJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        List<ItemPedido> itens = entity.getItens().stream()
                .map(this::itemToDomain)
                .toList();

        return new Pedido(
                entity.getId(),
                entity.getClienteId(),
                entity.getRestauranteId(),
                itens,
                StatusPedido.valueOf(entity.getStatus()),
                entity.getValorTotal(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * Converte entidade JPA de item para dominio.
     *
     * @param entity entidade JPA do item
     * @return entidade de dominio do item
     */
    default ItemPedido itemToDomain(ItemPedidoJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new ItemPedido(
                entity.getId(),
                entity.getProdutoId(),
                entity.getNomeProduto(),
                entity.getQuantidade(),
                entity.getPrecoUnitario()
        );
    }

    /**
     * Converte entidade de dominio de pedido para JPA.
     *
     * @param pedido entidade de dominio
     * @return entidade JPA
     */
    default PedidoJpaEntity toJpa(Pedido pedido) {
        if (pedido == null) {
            return null;
        }

        PedidoJpaEntity entity = new PedidoJpaEntity();
        entity.setId(pedido.getId());
        entity.setClienteId(pedido.getClienteId());
        entity.setRestauranteId(pedido.getRestauranteId());
        entity.setStatus(pedido.getStatus().name());
        entity.setValorTotal(pedido.getValorTotal());
        entity.setCreatedAt(pedido.getCreatedAt());
        entity.setUpdatedAt(pedido.getUpdatedAt());

        List<ItemPedidoJpaEntity> itensJpa = pedido.getItens().stream()
                .map(item -> itemToJpa(item, entity))
                .toList();
        entity.setItens(itensJpa);

        return entity;
    }

    /**
     * Converte entidade de dominio de item para JPA.
     *
     * @param item   entidade de dominio do item
     * @param pedido entidade JPA do pedido pai
     * @return entidade JPA do item
     */
    default ItemPedidoJpaEntity itemToJpa(ItemPedido item, PedidoJpaEntity pedido) {
        if (item == null) {
            return null;
        }

        ItemPedidoJpaEntity entity = new ItemPedidoJpaEntity();
        entity.setId(item.getId());
        entity.setPedido(pedido);
        entity.setProdutoId(item.getProdutoId());
        entity.setNomeProduto(item.getNomeProduto());
        entity.setQuantidade(item.getQuantidade());
        entity.setPrecoUnitario(item.getPrecoUnitario());

        return entity;
    }
}
