package com.fiap.restaurante.adapter.outbound.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA que mapeia a tabela {@code restaurantes} no banco de dados.
 *
 * <p>Esta classe e um modelo de persistencia sem logica de negocio.
 * A conversao entre o dominio e esta entidade e feita pelo {@link RestauranteMapper}.</p>
 *
 * <p>Padrao utilizado: Data Mapper / JPA Entity (Infrastructure).</p>
 *
 * @author Danilo Fernando
 */
@Entity
@Table(name = "restaurantes")
@EntityListeners(AuditingEntityListener.class)
public class RestauranteJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Column(length = 500)
    private String endereco;

    @Column(length = 20)
    private String telefone;

    @Column(name = "dono_id", nullable = false)
    private UUID donoId;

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
    public RestauranteJpaEntity() {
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
     * Retorna o endereco.
     * @return endereco
     */
    public String getEndereco() {
        return endereco;
    }

    /**
     * Define o endereco.
     * @param endereco endereco
     */
    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    /**
     * Retorna o telefone.
     * @return telefone
     */
    public String getTelefone() {
        return telefone;
    }

    /**
     * Define o telefone.
     * @param telefone telefone
     */
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    /**
     * Retorna o id do dono.
     * @return donoId
     */
    public UUID getDonoId() {
        return donoId;
    }

    /**
     * Define o id do dono.
     * @param donoId id do dono
     */
    public void setDonoId(UUID donoId) {
        this.donoId = donoId;
    }

    /**
     * Retorna se o restaurante esta ativo.
     * @return ativo
     */
    public boolean isAtivo() {
        return ativo;
    }

    /**
     * Define se o restaurante esta ativo.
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
