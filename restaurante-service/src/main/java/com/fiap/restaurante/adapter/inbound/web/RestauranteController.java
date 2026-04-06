package com.fiap.restaurante.adapter.inbound.web;

import com.fiap.restaurante.adapter.inbound.web.dto.CreateRestauranteRequest;
import com.fiap.restaurante.adapter.inbound.web.dto.UpdateRestauranteRequest;
import com.fiap.restaurante.application.dto.CreateRestauranteCommand;
import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.dto.RestauranteResponse;
import com.fiap.restaurante.application.dto.UpdateRestauranteCommand;
import com.fiap.restaurante.application.port.input.CreateRestaurantePort;
import com.fiap.restaurante.application.port.input.FindProdutoPort;
import com.fiap.restaurante.application.port.input.FindRestaurantePort;
import com.fiap.restaurante.application.port.input.PageResponse;
import com.fiap.restaurante.application.port.input.UpdateRestaurantePort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
 * Controller REST para operacoes de gestao de restaurantes.
 *
 * <p>Padrao utilizado: Adapter / Inbound Adapter (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
@RestController
@RequestMapping("/restaurantes")
@Tag(name = "Restaurantes", description = "Endpoints de gestao de restaurantes")
public class RestauranteController {

    private final CreateRestaurantePort createRestaurantePort;
    private final UpdateRestaurantePort updateRestaurantePort;
    private final FindRestaurantePort findRestaurantePort;
    private final FindProdutoPort findProdutoPort;

    /**
     * Cria uma nova instancia do controller.
     *
     * @param createRestaurantePort porta de criacao de restaurante
     * @param updateRestaurantePort porta de atualizacao de restaurante
     * @param findRestaurantePort   porta de consulta de restaurantes
     * @param findProdutoPort       porta de consulta de produtos
     */
    public RestauranteController(CreateRestaurantePort createRestaurantePort,
                                 UpdateRestaurantePort updateRestaurantePort,
                                 FindRestaurantePort findRestaurantePort,
                                 FindProdutoPort findProdutoPort) {
        this.createRestaurantePort = createRestaurantePort;
        this.updateRestaurantePort = updateRestaurantePort;
        this.findRestaurantePort = findRestaurantePort;
        this.findProdutoPort = findProdutoPort;
    }

    /**
     * Cria um novo restaurante vinculado ao dono autenticado.
     *
     * @param request        dados do restaurante
     * @param authentication autenticacao do dono
     * @return dados do restaurante criado com status 201
     */
    @Operation(summary = "Criar restaurante", description = "Cria um novo restaurante vinculado ao dono autenticado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Restaurante criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PostMapping
    public ResponseEntity<RestauranteResponse> create(@Valid @RequestBody CreateRestauranteRequest request,
                                                       Authentication authentication) {
        UUID donoId = UUID.fromString(authentication.getName());
        CreateRestauranteCommand command = new CreateRestauranteCommand(
                request.nome(),
                request.endereco(),
                request.telefone()
        );
        RestauranteResponse response = createRestaurantePort.execute(command, donoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Atualiza os dados de um restaurante existente.
     *
     * @param id             identificador do restaurante
     * @param request        novos dados do restaurante
     * @param authentication autenticacao do dono
     * @return dados do restaurante atualizado
     */
    @Operation(summary = "Atualizar restaurante", description = "Atualiza os dados de um restaurante existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Restaurante atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Restaurante nao encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<RestauranteResponse> update(@PathVariable UUID id,
                                                       @Valid @RequestBody UpdateRestauranteRequest request,
                                                       Authentication authentication) {
        UUID donoId = UUID.fromString(authentication.getName());
        UpdateRestauranteCommand command = new UpdateRestauranteCommand(
                request.nome(),
                request.endereco(),
                request.telefone()
        );
        RestauranteResponse response = updateRestaurantePort.execute(id, command, donoId);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca um restaurante por seu identificador.
     *
     * @param id identificador do restaurante
     * @return dados do restaurante encontrado
     */
    @Operation(summary = "Buscar restaurante por ID", description = "Retorna os dados de um restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Restaurante encontrado"),
            @ApiResponse(responseCode = "404", description = "Restaurante nao encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<RestauranteResponse> findById(@PathVariable UUID id) {
        RestauranteResponse response = findRestaurantePort.findById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista todos os restaurantes com paginacao.
     *
     * @param page numero da pagina (padrao 0)
     * @param size tamanho da pagina (padrao 20)
     * @return pagina de restaurantes
     */
    @Operation(summary = "Listar restaurantes", description = "Lista todos os restaurantes com paginacao")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de restaurantes retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<PageResponse<RestauranteResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<RestauranteResponse> response = findRestaurantePort.findAll(page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Retorna o cardapio (produtos publicados) de um restaurante.
     *
     * @param id   identificador do restaurante
     * @param page numero da pagina (padrao 0)
     * @param size tamanho da pagina (padrao 20)
     * @return pagina de produtos publicados
     */
    @Operation(summary = "Consultar cardapio", description = "Retorna os produtos publicados de um restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cardapio retornado com sucesso")
    })
    @GetMapping("/{id}/cardapio")
    public ResponseEntity<PageResponse<ProdutoResponse>> getCardapio(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<ProdutoResponse> response = findProdutoPort.findCardapio(id, page, size);
        return ResponseEntity.ok(response);
    }
}
