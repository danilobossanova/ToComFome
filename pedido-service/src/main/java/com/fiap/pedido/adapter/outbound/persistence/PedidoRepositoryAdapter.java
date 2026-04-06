package com.fiap.pedido.adapter.outbound.persistence;

import com.fiap.pedido.application.port.output.PedidoRepositoryPort;
import com.fiap.pedido.domain.entity.Pedido;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de saida que implementa a porta de repositorio de pedidos
 * usando JPA como mecanismo de persistencia.
 *
 * @author Danilo Fernando
 */
@Repository
@Transactional
public class PedidoRepositoryAdapter implements PedidoRepositoryPort {

    private final PedidoJpaRepository jpaRepository;
    private final PedidoMapper mapper;

    /**
     * Cria uma nova instancia do adaptador.
     *
     * @param jpaRepository repositorio JPA
     * @param mapper        mapper de conversao dominio/JPA
     */
    public PedidoRepositoryAdapter(PedidoJpaRepository jpaRepository, PedidoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Pedido> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Pedido> findByClienteId(UUID clienteId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return jpaRepository.findByClienteId(clienteId, pageable).stream()
                .map(mapper::toDomain)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Pedido> findAll(int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return jpaRepository.findAll(pageable).stream()
                .map(mapper::toDomain)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Pedido save(Pedido pedido) {
        PedidoJpaEntity entity = mapper.toJpa(pedido);
        PedidoJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long countByClienteId(UUID clienteId) {
        return jpaRepository.countByClienteId(clienteId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long countAll() {
        return jpaRepository.count();
    }
}
