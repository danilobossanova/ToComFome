package com.fiap.restaurante.adapter.outbound.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA que mapeia a tabela {@code produtos} no banco de dados.
 *
 * <p>Esta classe e um modelo de persistencia sem logica de negocio.
 * A conversao entre o dominio e esta entidade e feita pelo {@link ProdutoMapper}.</p>
 *
 * <p>Padrao utilizado: Data Mapper / JPA Entity (Infrastructure).</p>
 *
 * @author Danilo Fernando
 */
@Entity
@Table(name = "produtos")
@EntityListeners(AuditingEntityListener.class)
public class ProdutoJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    @Column(name = "restaurante_id", nullable = false)
    private UUID restauranteId;

    @Column(nullable = false)
    private boolean publicado;

    @Column(nullable = false)
    private boolean ativo;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Construtor padrao exigido pelo JPA.
     */
    public ProdutoJpaEntity() {
        // Construtor padrao JPA
    }

    /**
     * Retorna o identificador.
     * @return UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Define o identificador.
     * @param id UUID
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Retorna o nome.
     * @return nome
     */
    public String getNome() {
        return nome;
    }

    /**
     * Define o nome.
     * @param nome nome
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Retorna a descricao.
     * @return descricao
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Define a descricao.
     * @param descricao descricao
     */
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna o preco.
     * @return preco
     */
    public BigDecimal getPreco() {
        return preco;
    }

    /**
     * Define o preco.
     * @param preco preco
     */
    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    /**
     * Retorna a URL da imagem.
     * @return imagemUrl
     */
    public String getImagemUrl() {
        return imagemUrl;
    }

    /**
     * Define a URL da imagem.
     * @param imagemUrl URL da imagem
     */
    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    /**
     * Retorna o id do restaurante.
     * @return restauranteId
     */
    public UUID getRestauranteId() {
        return restauranteId;
    }

    /**
     * Define o id do restaurante.
     * @param restauranteId id do restaurante
     */
    public void setRestauranteId(UUID restauranteId) {
        this.restauranteId = restauranteId;
    }

    /**
     * Retorna se o produto esta publicado.
     * @return publicado
     */
    public boolean isPublicado() {
        return publicado;
    }

    /**
     * Define se o produto esta publicado.
     * @param publicado status de publicacao
     */
    public void setPublicado(boolean publicado) {
        this.publicado = publicado;
    }

    /**
     * Retorna se o produto esta ativo.
     * @return ativo
     */
    public boolean isAtivo() {
        return ativo;
    }

    /**
     * Define se o produto esta ativo.
     * @param ativo status de ativacao
     */
    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    /**
     * Retorna a data de criacao.
     * @return createdAt
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Define a data de criacao.
     * @param createdAt data de criacao
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Retorna a data de atualizacao.
     * @return updatedAt
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Define a data de atualizacao.
     * @param updatedAt data de atualizacao
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
