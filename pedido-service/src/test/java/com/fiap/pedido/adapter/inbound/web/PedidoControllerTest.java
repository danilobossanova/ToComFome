package com.fiap.pedido.adapter.inbound.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiap.pedido.adapter.config.JwtAuthenticationFilter;
import com.fiap.pedido.adapter.config.JwtTokenProvider;
import com.fiap.pedido.adapter.config.SecurityConfig;
import com.fiap.pedido.adapter.inbound.web.dto.CreatePedidoRequest;
import com.fiap.pedido.adapter.inbound.web.dto.ItemRequest;
import com.fiap.pedido.application.dto.ItemPedidoResponse;
import com.fiap.pedido.application.dto.PedidoResponse;
import com.fiap.pedido.application.port.input.ConfirmPedidoPort;
import com.fiap.pedido.application.port.input.CreatePedidoPort;
import com.fiap.pedido.application.port.input.FindPedidoPort;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integracao para o PedidoController.
 *
 * @author Danilo Fernando
 */
@WebMvcTest(PedidoController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtTokenProvider.class})
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreatePedidoPort createPedidoPort;

    @MockBean
    private ConfirmPedidoPort confirmPedidoPort;

    @MockBean
    private FindPedidoPort findPedidoPort;

    @Test
    @DisplayName("Deve criar pedido e retornar 201")
    @WithMockUser(username = "00000000-0000-0000-0000-000000000001", roles = "CLIENTE")
    void deveCriarPedidoERetornar201() throws Exception {
        // Arrange
        UUID restauranteId = UUID.randomUUID();
        UUID produtoId = UUID.randomUUID();

        CreatePedidoRequest request = new CreatePedidoRequest(
                restauranteId,
                List.of(new ItemRequest(produtoId, 2))
        );

        PedidoResponse response = criarPedidoResponse(restauranteId);
        when(createPedidoPort.execute(any(), any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.status").value("AGUARDANDO_CONFIRMACAO"));
    }

    @Test
    @DisplayName("Deve buscar pedido e retornar 200")
    @WithMockUser(username = "00000000-0000-0000-0000-000000000001", roles = "CLIENTE")
    void deveBuscarPedidoERetornar200() throws Exception {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        PedidoResponse response = criarPedidoResponse(UUID.randomUUID());
        when(findPedidoPort.findById(eq(pedidoId), any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/pedidos/" + pedidoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    @DisplayName("Deve retornar 403 para requisicao sem autenticacao")
    void deveRetornar403ParaRequisicaoSemAutenticacao() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    private PedidoResponse criarPedidoResponse(UUID restauranteId) {
        UUID pedidoId = UUID.randomUUID();
        UUID clienteId = UUID.fromString("00000000-0000-0000-0000-000000000001");

        ItemPedidoResponse item = new ItemPedidoResponse(
                UUID.randomUUID(), UUID.randomUUID(), "Hamburguer", 2,
                new BigDecimal("25.00"), new BigDecimal("50.00")
        );

        return new PedidoResponse(
                pedidoId, clienteId, restauranteId,
                List.of(item), "AGUARDANDO_CONFIRMACAO",
                new BigDecimal("50.00"), LocalDateTime.now()
        );
    }
}
