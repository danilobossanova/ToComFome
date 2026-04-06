package com.fiap.restaurante.adapter.outbound.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Repositorio JPA para a entidade {@link ProdutoJpaEntity}.
 *
 * <p>Padrao utilizado: Repository (Spring Data JPA).</p>
 *
 * @author Danilo Fernando
 */
public interface ProdutoJpaRepository extends JpaRepository<ProdutoJpaEntity, UUID> {

    /**
     * Busca todos os produtos de um restaurante com paginacao.
     *
     * @param restauranteId identificador do restaurante
     * @param pageable      configuracao de paginacao
     * @return pagina de produtos
     */
    Page<ProdutoJpaEntity> findByRestauranteId(UUID restauranteId, Pageable pageable);

    /**
     * Busca os produtos publicados e ativos de um restaurante com paginacao.
     *
     * @param restauranteId identificador do restaurante
     * @param pageable      configuracao de paginacao
     * @return pagina de produtos publicados e ativos
     */
    Page<ProdutoJpaEntity> findByRestauranteIdAndPublicadoTrueAndAtivoTrue(UUID restauranteId, Pageable pageable);

    /**
     * Busca todos os produtos pelos identificadores informados.
     *
     * @param ids lista de identificadores
     * @return lista de produtos encontrados
     */
    List<ProdutoJpaEntity> findAllByIdIn(List<UUID> ids);
}
