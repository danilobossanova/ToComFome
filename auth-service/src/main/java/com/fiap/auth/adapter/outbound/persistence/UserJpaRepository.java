package com.fiap.auth.adapter.outbound.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio JPA para a entidade {@link UserJpaEntity}.
 *
 * <p>Padrao utilizado: Repository (Spring Data JPA).</p>
 *
 * @author Danilo Fernando
 */
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {

    /**
     * Busca um usuario pelo email.
     *
     * @param email email do usuario
     * @return usuario encontrado ou vazio
     */
    Optional<UserJpaEntity> findByEmail(String email);

    /**
     * Verifica se ja existe um usuario com o email informado.
     *
     * @param email email a verificar
     * @return {@code true} se o email ja estiver cadastrado
     */
    boolean existsByEmail(String email);

    /**
     * Busca usuarios pelo id do restaurante com paginacao.
     *
     * @param restauranteId id do restaurante
     * @param pageable      configuracao de paginacao
     * @return pagina de usuarios
     */
    Page<UserJpaEntity> findByRestauranteId(UUID restauranteId, Pageable pageable);
}
