package com.fiap.restaurante.adapter.outbound.persistence;

import com.fiap.restaurante.domain.entity.Restaurante;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Mapper MapStruct para conversao entre {@link Restaurante} (dominio)
 * e {@link RestauranteJpaEntity} (JPA).
 *
 * <p>Padrao utilizado: Data Mapper (PoEAA), Mapper (MapStruct).</p>
 *
 * @author Danilo Fernando
 */
@Mapper(componentModel = "spring")
public interface RestauranteMapper {

    /**
     * Converte uma entidade de dominio para entidade JPA.
     *
     * @param restaurante entidade de dominio
     * @return entidade JPA
     */
    @Mapping(source = ".", target = "id", qualifiedByName = "extractId")
    @Mapping(source = ".", target = "nome", qualifiedByName = "extractNome")
    @Mapping(source = ".", target = "endereco", qualifiedByName = "extractEndereco")
    @Mapping(source = ".", target = "telefone", qualifiedByName = "extractTelefone")
    @Mapping(source = ".", target = "donoId", qualifiedByName = "extractDonoId")
    @Mapping(source = ".", target = "ativo", qualifiedByName = "extractAtivo")
    @Mapping(source = ".", target = "createdAt", qualifiedByName = "extractCreatedAt")
    @Mapping(source = ".", target = "updatedAt", qualifiedByName = "extractUpdatedAt")
    RestauranteJpaEntity toJpaEntity(Restaurante restaurante);

    /**
     * Converte uma entidade JPA para entidade de dominio.
     *
     * @param entity entidade JPA
     * @return entidade de dominio
     */
    default Restaurante toDomain(RestauranteJpaEntity entity) {
        return new Restaurante(
                entity.getId(),
                entity.getNome(),
                entity.getEndereco(),
                entity.getTelefone(),
                entity.getDonoId(),
                entity.isAtivo(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * Extrai o id do restaurante de dominio.
     * @param restaurante restaurante de dominio
     * @return UUID
     */
    @Named("extractId")
    default UUID extractId(Restaurante restaurante) {
        return restaurante.obterIdRestaurante();
    }

    /**
     * Extrai o nome do restaurante de dominio.
     * @param restaurante restaurante de dominio
     * @return nome
     */
    @Named("extractNome")
    default String extractNome(Restaurante restaurante) {
        return restaurante.obterNome();
    }

    /**
     * Extrai o endereco do restaurante de dominio.
     * @param restaurante restaurante de dominio
     * @return endereco
     */
    @Named("extractEndereco")
    default String extractEndereco(Restaurante restaurante) {
        return restaurante.obterEndereco();
    }

    /**
     * Extrai o telefone do restaurante de dominio.
     * @param restaurante restaurante de dominio
     * @return telefone
     */
    @Named("extractTelefone")
    default String extractTelefone(Restaurante restaurante) {
        return restaurante.obterTelefone();
    }

    /**
     * Extrai o donoId do restaurante de dominio.
     * @param restaurante restaurante de dominio
     * @return donoId
     */
    @Named("extractDonoId")
    default UUID extractDonoId(Restaurante restaurante) {
        return restaurante.obterDonoId();
    }

    /**
     * Extrai o ativo do restaurante de dominio.
     * @param restaurante restaurante de dominio
     * @return ativo
     */
    @Named("extractAtivo")
    default boolean extractAtivo(Restaurante restaurante) {
        return restaurante.isAtivo();
    }

    /**
     * Extrai o createdAt do restaurante de dominio.
     * @param restaurante restaurante de dominio
     * @return createdAt
     */
    @Named("extractCreatedAt")
    default LocalDateTime extractCreatedAt(Restaurante restaurante) {
        return restaurante.obterCreatedAt();
    }

    /**
     * Extrai o updatedAt do restaurante de dominio.
     * @param restaurante restaurante de dominio
     * @return updatedAt
     */
    @Named("extractUpdatedAt")
    default LocalDateTime extractUpdatedAt(Restaurante restaurante) {
        return restaurante.obterUpdatedAt();
    }
}
