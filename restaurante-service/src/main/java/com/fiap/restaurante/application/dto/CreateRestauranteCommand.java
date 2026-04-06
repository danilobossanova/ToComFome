package com.fiap.restaurante.application.dto;

/**
 * Comando para criacao de um novo restaurante.
 *
 * @author Danilo Fernando
 *
 * @param nome     nome do restaurante
 * @param endereco endereco do restaurante
 * @param telefone telefone do restaurante
 */
public record CreateRestauranteCommand(
        String nome,
        String endereco,
        String telefone
) {
}
