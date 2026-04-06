package com.fiap.auth.adapter.inbound.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de requisicao para criacao de usuario com validacoes de Bean Validation.
 *
 * @author Danilo Fernando
 *
 * @param nome  nome do usuario
 * @param email email do usuario
 * @param senha senha do usuario (minimo 6 caracteres)
 * @param role  papel do usuario
 */
public record CreateUserRequest(

        @NotBlank(message = "Nome e obrigatorio")
        String nome,

        @NotBlank(message = "Email e obrigatorio")
        @Email(message = "Formato de email invalido")
        String email,

        @NotBlank(message = "Senha e obrigatoria")
        @Size(min = 6, message = "Senha deve ter no minimo 6 caracteres")
        String senha,

        @NotBlank(message = "Role e obrigatoria")
        String role
) {
}
