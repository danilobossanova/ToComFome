package com.fiap.auth.adapter.config;

import com.fiap.auth.application.port.input.AuthenticatePort;
import com.fiap.auth.application.port.input.CreateFuncionarioPort;
import com.fiap.auth.application.port.input.CreateUserPort;
import com.fiap.auth.application.port.output.PasswordEncoderPort;
import com.fiap.auth.application.port.output.TokenProviderPort;
import com.fiap.auth.application.port.output.UserRepositoryPort;
import com.fiap.auth.application.usecase.AuthenticateUseCase;
import com.fiap.auth.application.usecase.CreateFuncionarioUseCase;
import com.fiap.auth.application.usecase.CreateUserUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracao de beans para injecao de dependencia dos casos de uso.
 *
 * <p>Registra os use cases como beans Spring, conectando as portas
 * de entrada aos adaptadores de saida.</p>
 *
 * <p>Padrao utilizado: Factory (Spring Configuration), Dependency Injection.</p>
 *
 * @author Danilo Fernando
 */
@Configuration
public class BeanConfig {

    /**
     * Cria o bean do caso de uso de criacao de usuario.
     *
     * @param userRepository  porta de repositorio
     * @param passwordEncoder porta de encoder de senhas
     * @return instancia do caso de uso
     */
    @Bean
    public CreateUserPort createUserPort(UserRepositoryPort userRepository,
                                         PasswordEncoderPort passwordEncoder) {
        return new CreateUserUseCase(userRepository, passwordEncoder);
    }

    /**
     * Cria o bean do caso de uso de autenticacao.
     *
     * @param userRepository  porta de repositorio
     * @param passwordEncoder porta de encoder de senhas
     * @param tokenProvider   porta de provedor de tokens
     * @return instancia do caso de uso
     */
    @Bean
    public AuthenticatePort authenticatePort(UserRepositoryPort userRepository,
                                              PasswordEncoderPort passwordEncoder,
                                              TokenProviderPort tokenProvider) {
        return new AuthenticateUseCase(userRepository, passwordEncoder, tokenProvider);
    }

    /**
     * Cria o bean do caso de uso de criacao de funcionario.
     *
     * @param userRepository  porta de repositorio
     * @param passwordEncoder porta de encoder de senhas
     * @return instancia do caso de uso
     */
    @Bean
    public CreateFuncionarioPort createFuncionarioPort(UserRepositoryPort userRepository,
                                                        PasswordEncoderPort passwordEncoder) {
        return new CreateFuncionarioUseCase(userRepository, passwordEncoder);
    }
}
