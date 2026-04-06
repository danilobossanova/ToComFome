package com.fiap.restaurante.adapter.outbound.persistence;

import com.fiap.restaurante.application.port.output.PageResult;
import com.fiap.restaurante.application.port.output.ProdutoRepositoryPort;
import com.fiap.restaurante.domain.entity.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de saida que implementa a porta de repositorio de produtos.
 *
 * <p>Converte entre entidades de dominio e entidades JPA utilizando o {@link ProdutoMapper}.</p>
 *
 * <p>Padrao utilizado: Adapter (Ports and Adapters / Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
@Component
public class ProdutoRepositoryAdapter implements ProdutoRepositoryPort {

    private final ProdutoJpaRepository jpaRepository;
    private final ProdutoMapper mapper;

    /**
     * Cria uma nova instancia do adaptador.
     *
     * @param jpaRepository repositorio JPA
     * @param mapper        mapper de conversao
     */
    public ProdutoRepositoryAdapter(ProdutoJpaRepository jpaRepository, ProdutoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Produto> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PageResult<Produto> findByRestauranteId(UUID restauranteId, int page, int size) {
        Page<ProdutoJpaEntity> jpaPage = jpaRepository.findByRestauranteId(restauranteId, PageRequest.of(page, size));
        return toPageResult(jpaPage);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PageResult<Produto> findByRestauranteIdAndPublicadoTrueAndAtivoTrue(UUID restauranteId, int page, int size) {
        Page<ProdutoJpaEntity> jpaPage = jpaRepository.findByRestauranteIdAndPublicadoTrueAndAtivoTrue(
                restauranteId, PageRequest.of(page, size));
        return toPageResult(jpaPage);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Produto save(Produto produto) {
        ProdutoJpaEntity entity = mapper.toJpaEntity(produto);
        ProdutoJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Produto> findAllByIdIn(List<UUID> ids) {
        return jpaRepository.findAllByIdIn(ids).stream()
                .map(mapper::toDomain)
                .toList();
    }

    private PageResult<Produto> toPageResult(Page<ProdutoJpaEntity> jpaPage) {
        return new PageResult<>(
                jpaPage.getContent().stream().map(mapper::toDomain).toList(),
                jpaPage.getNumber(),
                jpaPage.getSize(),
                jpaPage.getTotalElements(),
                jpaPage.getTotalPages()
        );
    }
}
