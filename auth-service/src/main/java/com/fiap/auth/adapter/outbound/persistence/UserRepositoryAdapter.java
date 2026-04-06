package com.fiap.auth.adapter.outbound.persistence;

import com.fiap.auth.application.port.output.UserRepositoryPort;
import com.fiap.auth.domain.entity.User;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de saida que implementa a porta de repositorio de usuarios.
 *
 * <p>Converte entre entidades de dominio e entidades JPA utilizando o {@link UserMapper}.</p>
 *
 * <p>Padrao utilizado: Adapter (Ports and Adapters / Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository jpaRepository;
    private final UserMapper mapper;

    /**
     * Cria uma nova instancia do adaptador.
     *
     * @param jpaRepository repositorio JPA
     * @param mapper        mapper de conversao
     */
    public UserRepositoryAdapter(UserJpaRepository jpaRepository, UserMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email)
                .map(mapper::toDomain);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public User save(User user) {
        UserJpaEntity entity = mapper.toJpaEntity(user);
        UserJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
}
