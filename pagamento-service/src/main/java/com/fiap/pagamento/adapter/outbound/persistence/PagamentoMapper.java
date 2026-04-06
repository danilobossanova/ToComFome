package com.fiap.pagamento.adapter.outbound.persistence;

import com.fiap.pagamento.domain.entity.Pagamento;
import com.fiap.pagamento.domain.valueobject.StatusPagamento;
import org.mapstruct.Mapper;

/**
 * Mapper MapStruct para conversao entre entidades de dominio e JPA.
 *
 * @author Danilo Fernando
 */
@Mapper(componentModel = "spring")
public interface PagamentoMapper {

    /**
     * Converte entidade JPA para dominio.
     *
     * @param entity entidade JPA
     * @return entidade de dominio
     */
    default Pagamento toDomain(PagamentoJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Pagamento(
                entity.getId(),
                entity.getPedidoId(),
                entity.getValor(),
                StatusPagamento.valueOf(entity.getStatus()),
                entity.getTentativas(),
                entity.getMotivoFalha(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * Converte entidade de dominio para JPA.
     *
     * @param pagamento entidade de dominio
     * @return entidade JPA
     */
    default PagamentoJpaEntity toJpa(Pagamento pagamento) {
        if (pagamento == null) {
            return null;
        }

        PagamentoJpaEntity entity = new PagamentoJpaEntity();
        entity.setId(pagamento.getId());
        entity.setPedidoId(pagamento.getPedidoId());
        entity.setValor(pagamento.getValor());
        entity.setStatus(pagamento.getStatus().name());
        entity.setTentativas(pagamento.getTentativas());
        entity.setMotivoFalha(pagamento.getMotivoFalha());
        entity.setCreatedAt(pagamento.getCreatedAt());
        entity.setUpdatedAt(pagamento.getUpdatedAt());

        return entity;
    }
}
