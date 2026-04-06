package com.fiap.auth.adapter.inbound.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiap.auth.adapter.config.JwtAuthenticationFilter;
import com.fiap.auth.adapter.config.SecurityConfig;
import com.fiap.auth.adapter.inbound.web.dto.CreateUserRequest;
import com.fiap.auth.adapter.inbound.web.dto.LoginRequest;
import com.fiap.auth.application.dto.AuthResponse;
import com.fiap.auth.application.dto.UserResponse;
import com.fiap.auth.application.port.input.AuthenticatePort;
import com.fiap.auth.application.port.input.CreateFuncionarioPort;
import com.fiap.auth.application.port.input.CreateUserPort;
import com.fiap.auth.application.port.output.TokenProviderPort;
import com.fiap.auth.domain.exception.InvalidCredentialsException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integracao para o controller {@link AuthController}.
 *
 * <p>Utiliza MockMvc para testar os endpoints REST sem subir o servidor.</p>
 *
 * @author Danilo Fernando
 */
@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateUserPort createUserPort;

    @MockBean
    private AuthenticatePort authenticatePort;

    @MockBean
    private CreateFuncionarioPort createFuncionarioPort;

    @MockBean
    private TokenProviderPort tokenProviderPort;

    @Test
    @DisplayName("Deve registrar usuario e retornar 201")
    void deveRegistrarUsuarioERetornar201() throws Exception {
        // Arrange
        CreateUserRequest request = new CreateUserRequest(
                "Joao Silva", "joao@email.com", "senha123", "CLIENTE"
        );

        UUID userId = UUID.randomUUID();
        UserResponse response = new UserResponse(
                userId, "Joao Silva", "joao@email.com", "CLIENTE", null, true, LocalDateTime.now()
        );

        when(createUserPort.execute(any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Joao Silva"))
                .andExpect(jsonPath("$.email").value("joao@email.com"))
                .andExpect(jsonPath("$.role").value("CLIENTE"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    @DisplayName("Deve retornar 400 quando dados de registro sao invalidos")
    void deveRetornar400QuandoDadosDeRegistroSaoInvalidos() throws Exception {
        // Arrange
        CreateUserRequest request = new CreateUserRequest(
                "", "", "123", ""
        );

        // Act & Assert
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve fazer login e retornar 200 com token")
    void deveFazerLoginERetornar200ComToken() throws Exception {
        // Arrange
        LoginRequest request = new LoginRequest("joao@email.com", "senha123");

        UUID userId = UUID.randomUUID();
        AuthResponse response = new AuthResponse(
                "jwt-token-gerado", userId, "Joao Silva", "joao@email.com", "CLIENTE"
        );

        when(authenticatePort.execute(any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-gerado"))
                .andExpect(jsonPath("$.nome").value("Joao Silva"))
                .andExpect(jsonPath("$.email").value("joao@email.com"));
    }

    @Test
    @DisplayName("Deve retornar 401 quando credenciais sao invalidas")
    void deveRetornar401QuandoCredenciaisSaoInvalidas() throws Exception {
        // Arrange
        LoginRequest request = new LoginRequest("joao@email.com", "senhaErrada");

        when(authenticatePort.execute(any())).thenThrow(new InvalidCredentialsException());

        // Act & Assert
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
