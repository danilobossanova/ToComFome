package com.fiap.restaurante.adapter.outbound.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio JPA para a entidade {@link RestauranteJpaEntity}.
 *
 * <p>Padrao utilizado: Repository (Spring Data JPA).</p>
 *
 * @author Danilo Fernando
 */
public interface RestauranteJpaRepository extends JpaRepository<RestauranteJpaEntity, UUID> {

    /**
     * Busca um restaurante pelo identificador do dono.
     *
     * @param donoId identificador do dono
     * @return restaurante encontrado ou vazio
     */
    Optional<RestauranteJpaEntity> findByDonoId(UUID donoId);
}
