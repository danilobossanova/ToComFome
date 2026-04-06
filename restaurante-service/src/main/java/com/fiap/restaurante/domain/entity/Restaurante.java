package com.fiap.restaurante.domain.entity;

import com.fiap.restaurante.domain.exception.DomainException;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de dominio que representa um restaurante no sistema.
 *
 * <p>Classe pura de dominio, sem dependencias de frameworks.
 * Todas as validacoes de negocio sao realizadas internamente.</p>
 *
 * <p>Padrao utilizado: Entity (DDD), Rich Domain Model.</p>
 *
 * @author Danilo Fernando
 */
public class Restaurante {

    private final UUID id;
    private String nome;
    private String endereco;
    private String telefone;
    private final UUID donoId;
    private boolean ativo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Cria um novo restaurante validando os campos obrigatorios.
     *
     * @param id        identificador unico (UUID v7)
     * @param nome      nome do restaurante
     * @param endereco  endereco do restaurante
     * @param telefone  telefone do restaurante
     * @param donoId    identificador do dono do restaurante
     * @param ativo     indica se o restaurante esta ativo
     * @param createdAt data de criacao
     * @param updatedAt data de atualizacao
     * @throws DomainException se alguma validacao falhar
     */
    public Restaurante(UUID id,
                       String nome,
                       String endereco,
                       String telefone,
                       UUID donoId,
                       boolean ativo,
                       LocalDateTime createdAt,
                       LocalDateTime updatedAt) {

        validarNome(nome);
        validarDonoId(donoId);

        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.telefone = telefone;
        this.donoId = donoId;
        this.ativo = ativo;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Desativa o restaurante (soft delete).
     */
    public void desativar() {
        this.ativo = false;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Ativa o restaurante.
     */
    public void ativar() {
        this.ativo = true;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Atualiza os dados do restaurante com validacao.
     *
     * @param nome     novo nome
     * @param endereco novo endereco
     * @param telefone novo telefone
     * @throws DomainException se o nome for invalido
     */
    public void atualizarDados(String nome, String endereco, String telefone) {
        validarNome(nome);
        this.nome = nome;
        this.endereco = endereco;
        this.telefone = telefone;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Verifica se o restaurante pertence ao dono informado.
     *
     * @param donoId identificador do dono
     * @return {@code true} se o restaurante pertence ao dono
     */
    public boolean pertenceAoDono(UUID donoId) {
        return this.donoId.equals(donoId);
    }

    /**
     * Verifica se o restaurante esta ativo.
     *
     * @return {@code true} se o restaurante estiver ativo
     */
    public boolean isAtivo() {
        return this.ativo;
    }

    /**
     * Retorna o identificador unico do restaurante.
     *
     * @return UUID do restaurante
     */
    public UUID obterIdRestaurante() {
        return this.id;
    }

    /**
     * Retorna o nome do restaurante.
     *
     * @return nome
     */
    public String obterNome() {
        return this.nome;
    }

    /**
     * Retorna o endereco do restaurante.
     *
     * @return endereco
     */
    public String obterEndereco() {
        return this.endereco;
    }

    /**
     * Retorna o telefone do restaurante.
     *
     * @return telefone
     */
    public String obterTelefone() {
        return this.telefone;
    }

    /**
     * Retorna o identificador do dono do restaurante.
     *
     * @return UUID do dono
     */
    public UUID obterDonoId() {
        return this.donoId;
    }

    /**
     * Retorna a data de criacao do restaurante.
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
            throw new DomainException("Nome do restaurante nao pode ser vazio");
        }
    }

    private void validarDonoId(UUID donoId) {
        if (donoId == null) {
            throw new DomainException("DonoId nao pode ser nulo");
        }
    }
}
