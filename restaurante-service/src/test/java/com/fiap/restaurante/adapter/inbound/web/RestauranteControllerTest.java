package com.fiap.restaurante.adapter.inbound.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiap.restaurante.adapter.config.JwtAuthenticationFilter;
import com.fiap.restaurante.adapter.config.JwtTokenProvider;
import com.fiap.restaurante.adapter.config.SecurityConfig;
import com.fiap.restaurante.adapter.inbound.web.dto.CreateRestauranteRequest;
import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.dto.RestauranteResponse;
import com.fiap.restaurante.application.port.input.CreateRestaurantePort;
import com.fiap.restaurante.application.port.input.FindProdutoPort;
import com.fiap.restaurante.application.port.input.FindRestaurantePort;
import com.fiap.restaurante.application.port.input.PageResponse;
import com.fiap.restaurante.application.port.input.UpdateRestaurantePort;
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
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integracao para o controller {@link RestauranteController}.
 *
 * <p>Utiliza MockMvc para testar os endpoints REST sem subir o servidor.</p>
 *
 * @author Danilo Fernando
 */
@WebMvcTest(RestauranteController.class)
@Import(SecurityConfig.class)
class RestauranteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateRestaurantePort createRestaurantePort;

    @MockBean
    private UpdateRestaurantePort updateRestaurantePort;

    @MockBean
    private FindRestaurantePort findRestaurantePort;

    @MockBean
    private FindProdutoPort findProdutoPort;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    @DisplayName("Deve criar restaurante e retornar 201")
    @WithMockUser(username = "550e8400-e29b-41d4-a716-446655440000", roles = {"DONO_RESTAURANTE"})
    void deveCriarRestauranteERetornar201() throws Exception {
        // Arrange
        CreateRestauranteRequest request = new CreateRestauranteRequest(
                "Restaurante Bom Sabor", "Rua A, 100", "(11) 99999-9999"
        );

        UUID restauranteId = UUID.randomUUID();
        UUID donoId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        RestauranteResponse response = new RestauranteResponse(
                restauranteId, "Restaurante Bom Sabor", "Rua A, 100", "(11) 99999-9999",
                donoId, true, LocalDateTime.now()
        );

        when(createRestaurantePort.execute(any(), any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/restaurantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Restaurante Bom Sabor"))
                .andExpect(jsonPath("$.endereco").value("Rua A, 100"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    @DisplayName("Deve buscar restaurante por ID e retornar 200")
    void deveBuscarRestaurantePorIdERetornar200() throws Exception {
        // Arrange
        UUID restauranteId = UUID.randomUUID();
        RestauranteResponse response = new RestauranteResponse(
                restauranteId, "Restaurante Teste", "Rua B", "(11) 88888-8888",
                UUID.randomUUID(), true, LocalDateTime.now()
        );

        when(findRestaurantePort.findById(restauranteId)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/restaurantes/{id}", restauranteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Restaurante Teste"));
    }

    @Test
    @DisplayName("Deve retornar cardapio com 200")
    void deveRetornarCardapioCom200() throws Exception {
        // Arrange
        UUID restauranteId = UUID.randomUUID();
        ProdutoResponse produto = new ProdutoResponse(
                UUID.randomUUID(), "Pizza", "Descricao", new BigDecimal("39.90"),
                null, restauranteId, true, true, LocalDateTime.now()
        );

        PageResponse<ProdutoResponse> pageResponse = new PageResponse<>(
                List.of(produto), 0, 20, 1, 1
        );

        when(findProdutoPort.findCardapio(eq(restauranteId), anyInt(), anyInt())).thenReturn(pageResponse);

        // Act & Assert
        mockMvc.perform(get("/restaurantes/{id}/cardapio", restauranteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Pizza"))
                .andExpect(jsonPath("$.content[0].publicado").value(true));
    }
}
