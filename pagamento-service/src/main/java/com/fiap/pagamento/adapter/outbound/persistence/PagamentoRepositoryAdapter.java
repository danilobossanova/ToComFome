package com.fiap.pagamento.adapter.outbound.persistence;

import com.fiap.pagamento.application.port.output.PagamentoRepositoryPort;
import com.fiap.pagamento.domain.entity.Pagamento;
import com.fiap.pagamento.domain.valueobject.StatusPagamento;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de saida que implementa a porta de repositorio de pagamentos
 * usando JPA como mecanismo de persistencia.
 *
 * @author Danilo Fernando
 */
@Repository
public class PagamentoRepositoryAdapter implements PagamentoRepositoryPort {

    private final PagamentoJpaRepository jpaRepository;
    private final PagamentoMapper mapper;

    /**
     * Cria uma nova instancia do adaptador.
     *
     * @param jpaRepository repositorio JPA
     * @param mapper        mapper de conversao dominio/JPA
     */
    public PagamentoRepositoryAdapter(PagamentoJpaRepository jpaRepository, PagamentoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Pagamento> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Pagamento> findByPedidoId(UUID pedidoId) {
        return jpaRepository.findByPedidoId(pedidoId).map(mapper::toDomain);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Pagamento> findByStatus(StatusPagamento status) {
        return jpaRepository.findByStatus(status.name()).stream()
                .map(mapper::toDomain)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Pagamento save(Pagamento pagamento) {
        PagamentoJpaEntity entity = mapper.toJpa(pagamento);
        PagamentoJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean existsByPedidoId(UUID pedidoId) {
        return jpaRepository.existsByPedidoId(pedidoId);
    }
}
