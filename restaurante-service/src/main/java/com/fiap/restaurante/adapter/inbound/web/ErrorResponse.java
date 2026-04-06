package com.fiap.restaurante.adapter.inbound.web;

import java.time.LocalDateTime;

/**
 * DTO padrao de resposta de erro da API.
 *
 * @author Danilo Fernando
 *
 * @param timestamp momento do erro
 * @param status    codigo HTTP
 * @param error     tipo do erro
 * @param message   mensagem descritiva
 * @param path      caminho da requisicao
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
