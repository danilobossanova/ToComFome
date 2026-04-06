package com.fiap.auth.adapter.outbound.persistence;

import com.fiap.auth.domain.valueobject.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade JPA que mapeia a tabela {@code users} no banco de dados.
 *
 * <p>Esta classe e um modelo de persistencia sem logica de negocio.
 * A conversao entre o dominio e esta entidade e feita pelo {@link UserMapper}.</p>
 *
 * <p>Padrao utilizado: Data Mapper / JPA Entity (Infrastructure).</p>
 *
 * @author Danilo Fernando
 */
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class UserJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "restaurante_id")
    private UUID restauranteId;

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
    public UserJpaEntity() {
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
     * Retorna o email.
     * @return email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Define o email.
     * @param email email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Retorna a senha codificada.
     * @return senha
     */
    public String getSenha() {
        return senha;
    }

    /**
     * Define a senha.
     * @param senha senha codificada
     */
    public void setSenha(String senha) {
        this.senha = senha;
    }

    /**
     * Retorna o role.
     * @return role
     */
    public Role getRole() {
        return role;
    }

    /**
     * Define o role.
     * @param role role
     */
    public void setRole(Role role) {
        this.role = role;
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
     * Retorna se o usuario esta ativo.
     * @return ativo
     */
    public boolean isAtivo() {
        return ativo;
    }

    /**
     * Define se o usuario esta ativo.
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
