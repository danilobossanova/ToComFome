package com.fiap.auth.adapter.inbound.web;

import com.fiap.auth.adapter.inbound.web.dto.CreateFuncionarioRequest;
import com.fiap.auth.adapter.inbound.web.dto.CreateUserRequest;
import com.fiap.auth.adapter.inbound.web.dto.LoginRequest;
import com.fiap.auth.application.dto.AuthResponse;
import com.fiap.auth.application.dto.AuthenticateCommand;
import com.fiap.auth.application.dto.CreateFuncionarioCommand;
import com.fiap.auth.application.dto.CreateUserCommand;
import com.fiap.auth.application.dto.UserResponse;
import com.fiap.auth.application.port.input.AuthenticatePort;
import com.fiap.auth.application.port.input.CreateFuncionarioPort;
import com.fiap.auth.application.port.input.CreateUserPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Controller REST para operacoes de autenticacao e registro de usuarios.
 *
 * <p>Padrao utilizado: Adapter / Inbound Adapter (Hexagonal Architecture).</p>
 *
 * @author Danilo Fernando
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticacao", description = "Endpoints de autenticacao e registro de usuarios")
public class AuthController {

    private final CreateUserPort createUserPort;
    private final AuthenticatePort authenticatePort;
    private final CreateFuncionarioPort createFuncionarioPort;

    /**
     * Cria uma nova instancia do controller.
     *
     * @param createUserPort         porta de criacao de usuario
     * @param authenticatePort       porta de autenticacao
     * @param createFuncionarioPort  porta de criacao de funcionario
     */
    public AuthController(CreateUserPort createUserPort,
                          AuthenticatePort authenticatePort,
                          CreateFuncionarioPort createFuncionarioPort) {
        this.createUserPort = createUserPort;
        this.authenticatePort = authenticatePort;
        this.createFuncionarioPort = createFuncionarioPort;
    }

    /**
     * Registra um novo usuario no sistema.
     *
     * @param request dados do usuario a ser criado
     * @return dados do usuario criado com status 201
     */
    @Operation(summary = "Registrar novo usuario", description = "Cria um novo usuario no sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "409", description = "Email ja cadastrado")
    })
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody CreateUserRequest request) {
        CreateUserCommand command = new CreateUserCommand(
                request.nome(),
                request.email(),
                request.senha(),
                request.role()
        );
        UserResponse response = createUserPort.execute(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Autentica um usuario e retorna o token JWT.
     *
     * @param request credenciais do usuario
     * @return token JWT e dados do usuario
     */
    @Operation(summary = "Login", description = "Autentica o usuario e retorna token JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Autenticacao bem-sucedida"),
            @ApiResponse(responseCode = "401", description = "Credenciais invalidas")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthenticateCommand command = new AuthenticateCommand(
                request.email(),
                request.senha()
        );
        AuthResponse response = authenticatePort.execute(command);
        return ResponseEntity.ok(response);
    }

    /**
     * Cria um funcionario vinculado ao restaurante do dono autenticado.
     *
     * @param request        dados do funcionario
     * @param authentication autenticacao do dono do restaurante
     * @return dados do funcionario criado com status 201
     */
    @Operation(summary = "Criar funcionario", description = "Cria um funcionario vinculado ao restaurante do dono autenticado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Funcionario criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "409", description = "Email ja cadastrado")
    })
    @PostMapping("/funcionarios")
    public ResponseEntity<UserResponse> createFuncionario(
            @Valid @RequestBody CreateFuncionarioRequest request,
            Authentication authentication) {

        UUID donoId = UUID.fromString(authentication.getName());
        CreateFuncionarioCommand command = new CreateFuncionarioCommand(
                request.nome(),
                request.email(),
                request.senha(),
                null
        );
        UserResponse response = createFuncionarioPort.execute(command, donoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
