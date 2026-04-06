package com.fiap.pedido.adapter.inbound.web;

import com.fiap.pedido.adapter.inbound.web.dto.CreatePedidoRequest;
import com.fiap.pedido.adapter.inbound.web.dto.ItemRequest;
import com.fiap.pedido.application.dto.CreatePedidoCommand;
import com.fiap.pedido.application.dto.ItemCommand;
import com.fiap.pedido.application.dto.PageResponse;
import com.fiap.pedido.application.dto.PedidoResponse;
import com.fiap.pedido.application.port.input.ConfirmPedidoPort;
import com.fiap.pedido.application.port.input.CreatePedidoPort;
import com.fiap.pedido.application.port.input.FindPedidoPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Controller REST para gestao de pedidos.
 *
 * <p>Expoe endpoints para criacao, confirmacao e consulta de pedidos.
 * Extrai o clienteId e a role do token JWT via SecurityContext.</p>
 *
 * @author Danilo Fernando
 */
@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos", description = "Gestao de pedidos")
public class PedidoController {

    private static final String ROLE_TI = "ROLE_TI";

    private final CreatePedidoPort createPedidoPort;
    private final ConfirmPedidoPort confirmPedidoPort;
    private final FindPedidoPort findPedidoPort;

    /**
     * Cria uma nova instancia do controller.
     *
     * @param createPedidoPort  porta de criacao de pedidos
     * @param confirmPedidoPort porta de confirmacao de pedidos
     * @param findPedidoPort    porta de consulta de pedidos
     */
    public PedidoController(CreatePedidoPort createPedidoPort,
                            ConfirmPedidoPort confirmPedidoPort,
                            FindPedidoPort findPedidoPort) {
        this.createPedidoPort = createPedidoPort;
        this.confirmPedidoPort = confirmPedidoPort;
        this.findPedidoPort = findPedidoPort;
    }

    /**
     * Cria um novo pedido.
     *
     * @param request dados do pedido
     * @return pedido criado com status 201
     */
    @PostMapping
    @Operation(summary = "Criar pedido", description = "Cria um novo pedido para o cliente autenticado")
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody CreatePedidoRequest request) {
        UUID clienteId = extractClienteId();

        CreatePedidoCommand command = new CreatePedidoCommand(
                request.restauranteId(),
                request.itens().stream()
                        .map(this::toItemCommand)
                        .toList()
        );

        PedidoResponse response = createPedidoPort.execute(command, clienteId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Confirma um pedido existente.
     *
     * @param id identificador do pedido
     * @return pedido confirmado
     */
    @PutMapping("/{id}/confirmar")
    @Operation(summary = "Confirmar pedido", description = "Confirma um pedido existente e envia para pagamento")
    public ResponseEntity<PedidoResponse> confirmar(@PathVariable UUID id) {
        UUID clienteId = extractClienteId();
        PedidoResponse response = confirmPedidoPort.execute(id, clienteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca um pedido por ID.
     *
     * @param id identificador do pedido
     * @return dados do pedido
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID", description = "Retorna os dados de um pedido especifico")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable UUID id) {
        UUID clienteId = extractClienteId();
        PedidoResponse response = findPedidoPort.findById(id, clienteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista pedidos com paginacao. Admins (TI) veem todos, clientes veem os proprios.
     *
     * @param page numero da pagina
     * @param size tamanho da pagina
     * @return pagina de pedidos
     */
    @GetMapping
    @Operation(summary = "Listar pedidos", description = "Lista pedidos do cliente ou todos (admin)")
    public ResponseEntity<PageResponse<PedidoResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(ROLE_TI::equals);

        if (isAdmin) {
            return ResponseEntity.ok(findPedidoPort.findAll(page, size));
        }

        UUID clienteId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(findPedidoPort.findByClienteId(clienteId, page, size));
    }

    private UUID extractClienteId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return UUID.fromString(auth.getName());
    }

    private ItemCommand toItemCommand(ItemRequest request) {
        return new ItemCommand(request.produtoId(), request.quantidade());
    }
}
