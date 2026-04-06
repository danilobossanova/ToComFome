package com.fiap.restaurante.domain.entity;

import com.fiap.restaurante.domain.exception.DomainException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidade de dominio que representa um produto de um restaurante.
 *
 * <p>Classe pura de dominio, sem dependencias de frameworks.
 * Todas as validacoes de negocio sao realizadas internamente.</p>
 *
 * <p>Padrao utilizado: Entity (DDD), Rich Domain Model.</p>
 *
 * @author Danilo Fernando
 */
public class Produto {

    private final UUID id;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private String imagemUrl;
    private final UUID restauranteId;
    private boolean publicado;
    private boolean ativo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Cria um novo produto validando os campos obrigatorios.
     *
     * @param id             identificador unico (UUID v7)
     * @param nome           nome do produto
     * @param descricao      descricao do produto
     * @param preco          preco do produto
     * @param imagemUrl      URL da imagem do produto
     * @param restauranteId  identificador do restaurante
     * @param publicado      indica se o produto esta publicado no cardapio
     * @param ativo          indica se o produto esta ativo
     * @param createdAt      data de criacao
     * @param updatedAt      data de atualizacao
     * @throws DomainException se alguma validacao falhar
     */
    public Produto(UUID id,
                   String nome,
                   String descricao,
                   BigDecimal preco,
                   String imagemUrl,
                   UUID restauranteId,
                   boolean publicado,
                   boolean ativo,
                   LocalDateTime createdAt,
                   LocalDateTime updatedAt) {

        validarNome(nome);
        validarPreco(preco);
        validarRestauranteId(restauranteId);

        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.imagemUrl = imagemUrl;
        this.restauranteId = restauranteId;
        this.publicado = publicado;
        this.ativo = ativo;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Publica o produto no cardapio.
     */
    public void publicar() {
        this.publicado = true;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Remove o produto do cardapio (despublica).
     */
    public void despublicar() {
        this.publicado = false;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Desativa o produto (soft delete).
     */
    public void desativar() {
        this.ativo = false;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Ativa o produto.
     */
    public void ativar() {
        this.ativo = true;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Atualiza os dados do produto com validacao.
     *
     * @param nome      novo nome
     * @param descricao nova descricao
     * @param preco     novo preco
     * @param imagemUrl nova URL da imagem
     * @throws DomainException se algum campo for invalido
     */
    public void atualizarDados(String nome, String descricao, BigDecimal preco, String imagemUrl) {
        validarNome(nome);
        validarPreco(preco);
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.imagemUrl = imagemUrl;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Verifica se o produto esta publicado no cardapio.
     *
     * @return {@code true} se o produto estiver publicado
     */
    public boolean isPublicado() {
        return this.publicado;
    }

    /**
     * Verifica se o produto esta ativo.
     *
     * @return {@code true} se o produto estiver ativo
     */
    public boolean isAtivo() {
        return this.ativo;
    }

    /**
     * Verifica se o produto pertence ao restaurante informado.
     *
     * @param restauranteId identificador do restaurante
     * @return {@code true} se o produto pertence ao restaurante
     */
    public boolean pertenceAoRestaurante(UUID restauranteId) {
        return this.restauranteId.equals(restauranteId);
    }

    /**
     * Retorna o identificador unico do produto.
     *
     * @return UUID do produto
     */
    public UUID obterId() {
        return this.id;
    }

    /**
     * Retorna o nome do produto.
     *
     * @return nome
     */
    public String obterNome() {
        return this.nome;
    }

    /**
     * Retorna a descricao do produto.
     *
     * @return descricao
     */
    public String obterDescricao() {
        return this.descricao;
    }

    /**
     * Retorna o preco do produto.
     *
     * @return preco
     */
    public BigDecimal obterPreco() {
        return this.preco;
    }

    /**
     * Retorna a URL da imagem do produto.
     *
     * @return URL da imagem
     */
    public String obterImagemUrl() {
        return this.imagemUrl;
    }

    /**
     * Retorna o identificador do restaurante.
     *
     * @return UUID do restaurante
     */
    public UUID obterRestauranteId() {
        return this.restauranteId;
    }

    /**
     * Retorna a data de criacao do produto.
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
            throw new DomainException("Nome do produto nao pode ser vazio");
        }
    }

    private void validarPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("Preco do produto deve ser maior que zero");
        }
    }

    private void validarRestauranteId(UUID restauranteId) {
        if (restauranteId == null) {
            throw new DomainException("RestauranteId nao pode ser nulo");
        }
    }
}
