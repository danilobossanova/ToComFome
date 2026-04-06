package com.fiap.restaurante.adapter.inbound.web;

import com.fiap.restaurante.adapter.inbound.web.dto.CreateProdutoRequest;
import com.fiap.restaurante.adapter.inbound.web.dto.UpdateProdutoRequest;
import com.fiap.restaurante.application.dto.CreateProdutoCommand;
import com.fiap.restaurante.application.dto.ProdutoResponse;
import com.fiap.restaurante.application.dto.UpdateProdutoCommand;
import com.fiap.restaurante.application.port.input.CreateProdutoPort;
import com.fiap.restaurante.application.port.input.DeleteProdutoPort;
import com.fiap.restaurante.application.port.input.FindProdutoPort;
import com.fiap.restaurante.application.port.input.PageResponse;
import com.fiap.restaurante.application.port.input.ToggleProdutoPublicacaoPort;
import com.fiap.restaurante.application.port.input.UpdateProdutoPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Controller REST para operacoes de gestao de produtos de um restaurante.
 *
 * <p>Padrao utilizado: Adapter / Inbound Adapter (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
@RestController
@RequestMapping("/restaurantes/{restauranteId}/produtos")
@Tag(name = "Produtos", description = "Endpoints de gestao de produtos do restaurante")
public class ProdutoController {

    private final CreateProdutoPort createProdutoPort;
    private final UpdateProdutoPort updateProdutoPort;
    private final ToggleProdutoPublicacaoPort toggleProdutoPublicacaoPort;
    private final DeleteProdutoPort deleteProdutoPort;
    private final FindProdutoPort findProdutoPort;

    /**
     * Cria uma nova instancia do controller.
     *
     * @param createProdutoPort             porta de criacao de produto
     * @param updateProdutoPort             porta de atualizacao de produto
     * @param toggleProdutoPublicacaoPort   porta de publicar/despublicar produto
     * @param deleteProdutoPort             porta de exclusao logica de produto
     * @param findProdutoPort               porta de consulta de produtos
     */
    public ProdutoController(CreateProdutoPort createProdutoPort,
                             UpdateProdutoPort updateProdutoPort,
                             ToggleProdutoPublicacaoPort toggleProdutoPublicacaoPort,
                             DeleteProdutoPort deleteProdutoPort,
                             FindProdutoPort findProdutoPort) {
        this.createProdutoPort = createProdutoPort;
        this.updateProdutoPort = updateProdutoPort;
        this.toggleProdutoPublicacaoPort = toggleProdutoPublicacaoPort;
        this.deleteProdutoPort = deleteProdutoPort;
        this.findProdutoPort = findProdutoPort;
    }

    /**
     * Cria um novo produto no restaurante.
     *
     * @param restauranteId  identificador do restaurante
     * @param request        dados do produto
     * @param authentication autenticacao do dono
     * @return dados do produto criado com status 201
     */
    @Operation(summary = "Criar produto", description = "Cria um novo produto no restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Produto criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Restaurante nao encontrado")
    })
    @PostMapping
    public ResponseEntity<ProdutoResponse> create(@PathVariable UUID restauranteId,
                                                   @Valid @RequestBody CreateProdutoRequest request,
                                                   Authentication authentication) {
        UUID donoId = UUID.fromString(authentication.getName());
        CreateProdutoCommand command = new CreateProdutoCommand(
                request.nome(),
                request.descricao(),
                request.preco(),
                request.imagemUrl()
        );
        ProdutoResponse response = createProdutoPort.execute(restauranteId, command, donoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Atualiza os dados de um produto existente.
     *
     * @param restauranteId  identificador do restaurante
     * @param produtoId      identificador do produto
     * @param request        novos dados do produto
     * @param authentication autenticacao do dono
     * @return dados do produto atualizado
     */
    @Operation(summary = "Atualizar produto", description = "Atualiza os dados de um produto existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produto atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Produto ou restaurante nao encontrado")
    })
    @PutMapping("/{produtoId}")
    public ResponseEntity<ProdutoResponse> update(@PathVariable UUID restauranteId,
                                                   @PathVariable UUID produtoId,
                                                   @Valid @RequestBody UpdateProdutoRequest request,
                                                   Authentication authentication) {
        UUID donoId = UUID.fromString(authentication.getName());
        UpdateProdutoCommand command = new UpdateProdutoCommand(
                request.nome(),
                request.descricao(),
                request.preco(),
                request.imagemUrl()
        );
        ProdutoResponse response = updateProdutoPort.execute(restauranteId, produtoId, command, donoId);
        return ResponseEntity.ok(response);
    }

    /**
     * Publica um produto no cardapio.
     *
     * @param restauranteId  identificador do restaurante
     * @param produtoId      identificador do produto
     * @param authentication autenticacao do dono
     * @return dados do produto publicado
     */
    @Operation(summary = "Publicar produto", description = "Publica um produto no cardapio do restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produto publicado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Produto ou restaurante nao encontrado")
    })
    @PatchMapping("/{produtoId}/publicar")
    public ResponseEntity<ProdutoResponse> publicar(@PathVariable UUID restauranteId,
                                                     @PathVariable UUID produtoId,
                                                     Authentication authentication) {
        UUID donoId = UUID.fromString(authentication.getName());
        ProdutoResponse response = toggleProdutoPublicacaoPort.execute(restauranteId, produtoId, true, donoId);
        return ResponseEntity.ok(response);
    }

    /**
     * Despublica um produto do cardapio.
     *
     * @param restauranteId  identificador do restaurante
     * @param produtoId      identificador do produto
     * @param authentication autenticacao do dono
     * @return dados do produto despublicado
     */
    @Operation(summary = "Despublicar produto", description = "Remove um produto do cardapio do restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produto despublicado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Produto ou restaurante nao encontrado")
    })
    @PatchMapping("/{produtoId}/despublicar")
    public ResponseEntity<ProdutoResponse> despublicar(@PathVariable UUID restauranteId,
                                                        @PathVariable UUID produtoId,
                                                        Authentication authentication) {
        UUID donoId = UUID.fromString(authentication.getName());
        ProdutoResponse response = toggleProdutoPublicacaoPort.execute(restauranteId, produtoId, false, donoId);
        return ResponseEntity.ok(response);
    }

    /**
     * Exclui logicamente (soft delete) um produto.
     *
     * @param restauranteId  identificador do restaurante
     * @param produtoId      identificador do produto
     * @param authentication autenticacao do dono
     * @return resposta sem conteudo (204)
     */
    @Operation(summary = "Excluir produto", description = "Exclui logicamente um produto do restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Produto excluido com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Produto ou restaurante nao encontrado")
    })
    @DeleteMapping("/{produtoId}")
    public ResponseEntity<Void> delete(@PathVariable UUID restauranteId,
                                        @PathVariable UUID produtoId,
                                        Authentication authentication) {
        UUID donoId = UUID.fromString(authentication.getName());
        deleteProdutoPort.execute(restauranteId, produtoId, donoId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Lista todos os produtos de um restaurante com paginacao.
     *
     * @param restauranteId identificador do restaurante
     * @param page          numero da pagina (padrao 0)
     * @param size          tamanho da pagina (padrao 20)
     * @return pagina de produtos
     */
    @Operation(summary = "Listar produtos", description = "Lista todos os produtos de um restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de produtos retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<PageResponse<ProdutoResponse>> findAll(
            @PathVariable UUID restauranteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<ProdutoResponse> response = findProdutoPort.findByRestauranteId(restauranteId, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca um produto por seu identificador.
     *
     * @param restauranteId identificador do restaurante
     * @param produtoId     identificador do produto
     * @return dados do produto encontrado
     */
    @Operation(summary = "Buscar produto por ID", description = "Retorna os dados de um produto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produto encontrado"),
            @ApiResponse(responseCode = "404", description = "Produto nao encontrado")
    })
    @GetMapping("/{produtoId}")
    public ResponseEntity<ProdutoResponse> findById(@PathVariable UUID restauranteId,
                                                     @PathVariable UUID produtoId) {
        ProdutoResponse response = findProdutoPort.findById(restauranteId, produtoId);
        return ResponseEntity.ok(response);
    }
}
