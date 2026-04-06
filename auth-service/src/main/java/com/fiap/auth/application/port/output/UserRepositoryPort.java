package com.fiap.auth.application.port.output;

import com.fiap.auth.domain.entity.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saida para persistencia de usuarios.
 *
 * <p>Padrao utilizado: Output Port / Repository Port (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
public interface UserRepositoryPort {

    /**
     * Busca um usuario pelo identificador.
     *
     * @param id identificador do usuario
     * @return usuario encontrado ou vazio
     */
    Optional<User> findById(UUID id);

    /**
     * Busca um usuario pelo email.
     *
     * @param email email do usuario
     * @return usuario encontrado ou vazio
     */
    Optional<User> findByEmail(String email);

    /**
     * Verifica se ja existe um usuario com o email informado.
     *
     * @param email email a verificar
     * @return {@code true} se o email ja estiver cadastrado
     */
    boolean existsByEmail(String email);

    /**
     * Persiste um usuario.
     *
     * @param user usuario a ser salvo
     * @return usuario persistido
     */
    User save(User user);
}
