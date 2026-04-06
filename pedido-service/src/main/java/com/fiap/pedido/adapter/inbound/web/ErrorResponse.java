package com.fiap.pedido.adapter.inbound.web;

import java.time.LocalDateTime;

/**
 * DTO padrao para respostas de erro da API.
 *
 * @param timestamp momento do erro
 * @param status    codigo HTTP
 * @param error     descricao do erro HTTP
 * @param message   mensagem detalhada do erro
 * @param path      caminho da requisicao
 * @author Danilo Fernando
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
