package com.fiap.auth.adapter.outbound.persistence;

import com.fiap.auth.domain.entity.User;
import com.fiap.auth.domain.valueobject.Email;
import com.fiap.auth.domain.valueobject.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * Mapper MapStruct para conversao entre {@link User} (dominio) e {@link UserJpaEntity} (JPA).
 *
 * <p>Padrao utilizado: Data Mapper (PoEAA), Mapper (MapStruct).</p>
 *
 * @author Danilo Fernando
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Converte uma entidade de dominio para entidade JPA.
     *
     * @param user entidade de dominio
     * @return entidade JPA
     */
    @Mapping(source = ".", target = "id", qualifiedByName = "extractId")
    @Mapping(source = ".", target = "nome", qualifiedByName = "extractNome")
    @Mapping(source = ".", target = "email", qualifiedByName = "extractEmailString")
    @Mapping(source = ".", target = "senha", qualifiedByName = "extractSenha")
    @Mapping(source = ".", target = "role", qualifiedByName = "extractRole")
    @Mapping(source = ".", target = "restauranteId", qualifiedByName = "extractRestauranteId")
    @Mapping(source = ".", target = "ativo", qualifiedByName = "extractAtivo")
    @Mapping(source = ".", target = "createdAt", qualifiedByName = "extractCreatedAt")
    @Mapping(source = ".", target = "updatedAt", qualifiedByName = "extractUpdatedAt")
    UserJpaEntity toJpaEntity(User user);

    /**
     * Converte uma entidade JPA para entidade de dominio.
     *
     * @param entity entidade JPA
     * @return entidade de dominio
     */
    default User toDomain(UserJpaEntity entity) {
        return new User(
                entity.getId(),
                entity.getNome(),
                new Email(entity.getEmail()),
                entity.getSenha(),
                entity.getRole(),
                entity.getRestauranteId(),
                entity.isAtivo(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * Extrai o id do usuario de dominio.
     * @param user usuario de dominio
     * @return UUID
     */
    @Named("extractId")
    default java.util.UUID extractId(User user) {
        return user.obterIdUsuario();
    }

    /**
     * Extrai o nome do usuario de dominio.
     * @param user usuario de dominio
     * @return nome
     */
    @Named("extractNome")
    default String extractNome(User user) {
        return user.obterNome();
    }

    /**
     * Extrai o email como String do usuario de dominio.
     * @param user usuario de dominio
     * @return email
     */
    @Named("extractEmailString")
    default String extractEmailString(User user) {
        return user.obterEmail().valor();
    }

    /**
     * Extrai a senha do usuario de dominio.
     * @param user usuario de dominio
     * @return senha
     */
    @Named("extractSenha")
    default String extractSenha(User user) {
        return user.obterSenha();
    }

    /**
     * Extrai o role do usuario de dominio.
     * @param user usuario de dominio
     * @return role
     */
    @Named("extractRole")
    default Role extractRole(User user) {
        return user.obterRole();
    }

    /**
     * Extrai o restauranteId do usuario de dominio.
     * @param user usuario de dominio
     * @return restauranteId
     */
    @Named("extractRestauranteId")
    default java.util.UUID extractRestauranteId(User user) {
        return user.obterRestauranteId();
    }

    /**
     * Extrai o ativo do usuario de dominio.
     * @param user usuario de dominio
     * @return ativo
     */
    @Named("extractAtivo")
    default boolean extractAtivo(User user) {
        return user.isAtivo();
    }

    /**
     * Extrai o createdAt do usuario de dominio.
     * @param user usuario de dominio
     * @return createdAt
     */
    @Named("extractCreatedAt")
    default java.time.LocalDateTime extractCreatedAt(User user) {
        return user.obterCreatedAt();
    }

    /**
     * Extrai o updatedAt do usuario de dominio.
     * @param user usuario de dominio
     * @return updatedAt
     */
    @Named("extractUpdatedAt")
    default java.time.LocalDateTime extractUpdatedAt(User user) {
        return user.obterUpdatedAt();
    }
}
