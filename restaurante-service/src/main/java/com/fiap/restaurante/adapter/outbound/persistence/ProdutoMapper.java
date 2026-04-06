package com.fiap.restaurante.adapter.outbound.persistence;

import com.fiap.restaurante.domain.entity.Produto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Mapper MapStruct para conversao entre {@link Produto} (dominio)
 * e {@link ProdutoJpaEntity} (JPA).
 *
 * <p>Padrao utilizado: Data Mapper (PoEAA), Mapper (MapStruct).</p>
 *
 * @author Danilo Fernando
 */
@Mapper(componentModel = "spring")
public interface ProdutoMapper {

    /**
     * Converte uma entidade de dominio para entidade JPA.
     *
     * @param produto entidade de dominio
     * @return entidade JPA
     */
    @Mapping(source = ".", target = "id", qualifiedByName = "extractId")
    @Mapping(source = ".", target = "nome", qualifiedByName = "extractNome")
    @Mapping(source = ".", target = "descricao", qualifiedByName = "extractDescricao")
    @Mapping(source = ".", target = "preco", qualifiedByName = "extractPreco")
    @Mapping(source = ".", target = "imagemUrl", qualifiedByName = "extractImagemUrl")
    @Mapping(source = ".", target = "restauranteId", qualifiedByName = "extractRestauranteId")
    @Mapping(source = ".", target = "publicado", qualifiedByName = "extractPublicado")
    @Mapping(source = ".", target = "ativo", qualifiedByName = "extractAtivo")
    @Mapping(source = ".", target = "createdAt", qualifiedByName = "extractCreatedAt")
    @Mapping(source = ".", target = "updatedAt", qualifiedByName = "extractUpdatedAt")
    ProdutoJpaEntity toJpaEntity(Produto produto);

    /**
     * Converte uma entidade JPA para entidade de dominio.
     *
     * @param entity entidade JPA
     * @return entidade de dominio
     */
    default Produto toDomain(ProdutoJpaEntity entity) {
        return new Produto(
                entity.getId(),
                entity.getNome(),
                entity.getDescricao(),
                entity.getPreco(),
                entity.getImagemUrl(),
                entity.getRestauranteId(),
                entity.isPublicado(),
                entity.isAtivo(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * Extrai o id do produto de dominio.
     * @param produto produto de dominio
     * @return UUID
     */
    @Named("extractId")
    default UUID extractId(Produto produto) {
        return produto.obterId();
    }

    /**
     * Extrai o nome do produto de dominio.
     * @param produto produto de dominio
     * @return nome
     */
    @Named("extractNome")
    default String extractNome(Produto produto) {
        return produto.obterNome();
    }

    /**
     * Extrai a descricao do produto de dominio.
     * @param produto produto de dominio
     * @return descricao
     */
    @Named("extractDescricao")
    default String extractDescricao(Produto produto) {
        return produto.obterDescricao();
    }

    /**
     * Extrai o preco do produto de dominio.
     * @param produto produto de dominio
     * @return preco
     */
    @Named("extractPreco")
    default BigDecimal extractPreco(Produto produto) {
        return produto.obterPreco();
    }

    /**
     * Extrai a URL da imagem do produto de dominio.
     * @param produto produto de dominio
     * @return imagemUrl
     */
    @Named("extractImagemUrl")
    default String extractImagemUrl(Produto produto) {
        return produto.obterImagemUrl();
    }

    /**
     * Extrai o restauranteId do produto de dominio.
     * @param produto produto de dominio
     * @return restauranteId
     */
    @Named("extractRestauranteId")
    default UUID extractRestauranteId(Produto produto) {
        return produto.obterRestauranteId();
    }

    /**
     * Extrai o publicado do produto de dominio.
     * @param produto produto de dominio
     * @return publicado
     */
    @Named("extractPublicado")
    default boolean extractPublicado(Produto produto) {
        return produto.isPublicado();
    }

    /**
     * Extrai o ativo do produto de dominio.
     * @param produto produto de dominio
     * @return ativo
     */
    @Named("extractAtivo")
    default boolean extractAtivo(Produto produto) {
        return produto.isAtivo();
    }

    /**
     * Extrai o createdAt do produto de dominio.
     * @param produto produto de dominio
     * @return createdAt
     */
    @Named("extractCreatedAt")
    default LocalDateTime extractCreatedAt(Produto produto) {
        return produto.obterCreatedAt();
    }

    /**
     * Extrai o updatedAt do produto de dominio.
     * @param produto produto de dominio
     * @return updatedAt
     */
    @Named("extractUpdatedAt")
    default LocalDateTime extractUpdatedAt(Produto produto) {
        return produto.obterUpdatedAt();
    }
}
