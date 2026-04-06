package com.fiap.restaurante.adapter.outbound.persistence;

import com.fiap.restaurante.application.port.output.PageResult;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.domain.entity.Restaurante;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de saida que implementa a porta de repositorio de restaurantes.
 *
 * <p>Converte entre entidades de dominio e entidades JPA utilizando o {@link RestauranteMapper}.</p>
 *
 * <p>Padrao utilizado: Adapter (Ports and Adapters / Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
@Component
public class RestauranteRepositoryAdapter implements RestauranteRepositoryPort {

    private final RestauranteJpaRepository jpaRepository;
    private final RestauranteMapper mapper;

    /**
     * Cria uma nova instancia do adaptador.
     *
     * @param jpaRepository repositorio JPA
     * @param mapper        mapper de conversao
     */
    public RestauranteRepositoryAdapter(RestauranteJpaRepository jpaRepository,
                                        RestauranteMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Restaurante> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PageResult<Restaurante> findAll(int page, int size) {
        Page<RestauranteJpaEntity> jpaPage = jpaRepository.findAll(PageRequest.of(page, size));
        return new PageResult<>(
                jpaPage.getContent().stream().map(mapper::toDomain).toList(),
                jpaPage.getNumber(),
                jpaPage.getSize(),
                jpaPage.getTotalElements(),
                jpaPage.getTotalPages()
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Restaurante save(Restaurante restaurante) {
        RestauranteJpaEntity entity = mapper.toJpaEntity(restaurante);
        RestauranteJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Restaurante> findByDonoId(UUID donoId) {
        return jpaRepository.findByDonoId(donoId)
                .map(mapper::toDomain);
    }
}
