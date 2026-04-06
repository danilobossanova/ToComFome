package com.fiap.restaurante.adapter.inbound.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiap.restaurante.adapter.config.JwtAuthenticationFilter;
import com.fiap.restaurante.adapter.config.JwtTokenProvider;
import com.fiap.restaurante.adapter.config.SecurityConfig;
import com.fiap.restaurante.adapter.inbound.web.dto.CreateProdutoRequest;
import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.port.input.CreateProdutoPort;
import com.fiap.restaurante.application.port.input.DeleteProdutoPort;
import com.fiap.restaurante.application.port.input.FindProdutoPort;
import com.fiap.restaurante.application.port.input.ToggleProdutoPublicacaoPort;
import com.fiap.restaurante.application.port.input.UpdateProdutoPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integracao para o controller {@link ProdutoController}.
 *
 * <p>Utiliza MockMvc para testar os endpoints REST sem subir o servidor.</p>
 *
 * @author Danilo Fernando
 */
@WebMvcTest(ProdutoController.class)
@Import(SecurityConfig.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateProdutoPort createProdutoPort;

    @MockBean
    private UpdateProdutoPort updateProdutoPort;

    @MockBean
    private ToggleProdutoPublicacaoPort toggleProdutoPublicacaoPort;

    @MockBean
    private DeleteProdutoPort deleteProdutoPort;

    @MockBean
    private FindProdutoPort findProdutoPort;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    @DisplayName("Deve criar produto e retornar 201")
    @WithMockUser(username = "550e8400-e29b-41d4-a716-446655440000", roles = {"DONO_RESTAURANTE"})
    void deveCriarProdutoERetornar201() throws Exception {
        // Arrange
        UUID restauranteId = UUID.randomUUID();
        CreateProdutoRequest request = new CreateProdutoRequest(
                "Pizza Margherita", "Pizza com tomate e mussarela",
                new BigDecimal("39.90"), "https://example.com/pizza.jpg"
        );

        ProdutoResponse response = new ProdutoResponse(
                UUID.randomUUID(), "Pizza Margherita", "Pizza com tomate e mussarela",
                new BigDecimal("39.90"), "https://example.com/pizza.jpg",
                restauranteId, false, true, LocalDateTime.now()
        );

        when(createProdutoPort.execute(eq(restauranteId), any(), any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/restaurantes/{restauranteId}/produtos", restauranteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Pizza Margherita"))
                .andExpect(jsonPath("$.preco").value(39.90))
                .andExpect(jsonPath("$.publicado").value(false));
    }

    @Test
    @DisplayName("Deve publicar produto e retornar 200")
    @WithMockUser(username = "550e8400-e29b-41d4-a716-446655440000", roles = {"DONO_RESTAURANTE"})
    void devePublicarProdutoERetornar200() throws Exception {
        // Arrange
        UUID restauranteId = UUID.randomUUID();
        UUID produtoId = UUID.randomUUID();

        ProdutoResponse response = new ProdutoResponse(
                produtoId, "Pizza Margherita", "Pizza com tomate e mussarela",
                new BigDecimal("39.90"), "https://example.com/pizza.jpg",
                restauranteId, true, true, LocalDateTime.now()
        );

        when(toggleProdutoPublicacaoPort.execute(eq(restauranteId), eq(produtoId), eq(true), any()))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(patch("/restaurantes/{restauranteId}/produtos/{produtoId}/publicar",
                        restauranteId, produtoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicado").value(true));
    }
}
