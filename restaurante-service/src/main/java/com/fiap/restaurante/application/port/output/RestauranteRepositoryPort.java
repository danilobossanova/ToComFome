package com.fiap.restaurante.application.port.output;

import com.fiap.restaurante.domain.entity.Restaurante;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saida para persistencia de restaurantes.
 *
 * <p>Padrao utilizado: Output Port (Hexagonal Architecture), Repository (DDD).</p>
 *
 * @author Danilo Fernando
 */
public interface RestauranteRepositoryPort {

    /**
     * Busca um restaurante por seu identificador.
     *
     * @param id identificador do restaurante
     * @return restaurante encontrado ou vazio
     */
    Optional<Restaurante> findById(UUID id);

    /**
     * Busca todos os restaurantes com paginacao.
     *
     * @param page numero da pagina
     * @param size tamanho da pagina
     * @return resultado paginado de restaurantes
     */
    PageResult<Restaurante> findAll(int page, int size);

    /**
     * Persiste um restaurante.
     *
     * @param restaurante restaurante a ser salvo
     * @return restaurante salvo
     */
    Restaurante save(Restaurante restaurante);

    /**
     * Busca um restaurante pelo identificador do dono.
     *
     * @param donoId identificador do dono
     * @return restaurante encontrado ou vazio
     */
    Optional<Restaurante> findByDonoId(UUID donoId);
}
