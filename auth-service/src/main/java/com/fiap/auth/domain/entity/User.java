package com.fiap.auth.domain.entity;

import com.fiap.auth.domain.exception.DomainException;
import com.fiap.auth.domain.valueobject.Email;
import com.fiap.auth.domain.valueobject.Role;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de dominio que representa um usuario do sistema.
 *
 * <p>Classe pura de dominio, sem dependencias de frameworks.
 * Todas as validacoes de negocio sao realizadas internamente.</p>
 *
 * <p>Padrao utilizado: Entity (DDD), Rich Domain Model.</p>
 *
 * @author Danilo Fernando
 */
public class User {

    private final UUID id;
    private String nome;
    private Email email;
    private String senha;
    private Role role;
    private UUID restauranteId;
    private boolean ativo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Cria um novo usuario validando os campos obrigatorios.
     *
     * @param id             identificador unico (UUID v7)
     * @param nome           nome do usuario
     * @param email          email do usuario (value object)
     * @param senha          senha ja codificada
     * @param role           papel do usuario
     * @param restauranteId  identificador do restaurante (pode ser nulo)
     * @param ativo          indica se o usuario esta ativo
     * @param createdAt      data de criacao
     * @param updatedAt      data de atualizacao
     * @throws DomainException se alguma validacao falhar
     */
    public User(UUID id,
                String nome,
                Email email,
                String senha,
                Role role,
                UUID restauranteId,
                boolean ativo,
                LocalDateTime createdAt,
                LocalDateTime updatedAt) {

        validarNome(nome);
        validarObrigatorios(email, role);

        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.role = role;
        this.restauranteId = restauranteId;
        this.ativo = ativo;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Desativa o usuario (soft delete).
     */
    public void desativar() {
        this.ativo = false;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Ativa o usuario.
     */
    public void ativar() {
        this.ativo = true;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Verifica se o usuario esta ativo.
     *
     * @return {@code true} se o usuario estiver ativo
     */
    public boolean isAtivo() {
        return this.ativo;
    }

    /**
     * Atualiza os dados do usuario com validacao.
     *
     * @param nome  novo nome
     * @param email novo email
     * @throws DomainException se algum campo for invalido
     */
    public void atualizarDados(String nome, Email email) {
        validarNome(nome);
        if (email == null) {
            throw new DomainException("Email nao pode ser nulo");
        }
        this.nome = nome;
        this.email = email;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Retorna o identificador unico do usuario.
     *
     * @return UUID do usuario
     */
    public UUID obterIdUsuario() {
        return this.id;
    }

    /**
     * Retorna o nome do usuario.
     *
     * @return nome
     */
    public String obterNome() {
        return this.nome;
    }

    /**
     * Retorna o email do usuario.
     *
     * @return email (value object)
     */
    public Email obterEmail() {
        return this.email;
    }

    /**
     * Retorna a senha codificada do usuario.
     *
     * @return senha codificada
     */
    public String obterSenha() {
        return this.senha;
    }

    /**
     * Retorna o papel do usuario no sistema.
     *
     * @return role
     */
    public Role obterRole() {
        return this.role;
    }

    /**
     * Retorna o identificador do restaurante associado.
     *
     * @return UUID do restaurante ou {@code null}
     */
    public UUID obterRestauranteId() {
        return this.restauranteId;
    }

    /**
     * Retorna a data de criacao do usuario.
     *
     * @return data de criacao
     */
    public LocalDateTime obterCreatedAt() {
        return this.createdAt;
    }

    /**
     * Retorna a data da ultima atualizacao.
     *
     * @return data de atualizacao
     */
    public LocalDateTime obterUpdatedAt() {
        return this.updatedAt;
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DomainException("Nome nao pode ser vazio");
        }
    }

    private void validarObrigatorios(Email email, Role role) {
        if (email == null) {
            throw new DomainException("Email nao pode ser nulo");
        }
        if (role == null) {
            throw new DomainException("Role nao pode ser nulo");
        }
    }
}
