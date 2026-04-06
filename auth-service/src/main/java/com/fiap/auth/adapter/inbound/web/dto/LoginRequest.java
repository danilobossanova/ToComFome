package com.fiap.auth.adapter.inbound.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de requisicao para login com validacoes de Bean Validation.
 *
 * @author Danilo Fernando
 *
 * @param email email do usuario
 * @param senha senha do usuario
 */
public record LoginRequest(

        @NotBlank(message = "Email e obrigatorio")
        String email,

        @NotBlank(message = "Senha e obrigatoria")
        String senha
) {
}
