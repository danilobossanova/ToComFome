package com.fiap.restaurante.application.dto;

/**
 * Comando para atualizacao de um restaurante existente.
 *
 * @author Danilo Fernando
 *
 * @param nome     novo nome do restaurante
 * @param endereco novo endereco do restaurante
 * @param telefone novo telefone do restaurante
 */
public record UpdateRestauranteCommand(
        String nome,
        String endereco,
        String telefone
) {
}
