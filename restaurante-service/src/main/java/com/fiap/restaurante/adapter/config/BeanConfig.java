package com.fiap.restaurante.adapter.config;

import com.fiap.restaurante.application.port.input.CreateProdutoPort;
import com.fiap.restaurante.application.port.input.CreateRestaurantePort;
import com.fiap.restaurante.application.port.input.DeleteProdutoPort;
import com.fiap.restaurante.application.port.input.FindProdutoPort;
import com.fiap.restaurante.application.port.input.FindRestaurantePort;
import com.fiap.restaurante.application.port.input.ToggleProdutoPublicacaoPort;
import com.fiap.restaurante.application.port.input.UpdateProdutoPort;
import com.fiap.restaurante.application.port.input.UpdateRestaurantePort;
import com.fiap.restaurante.application.port.output.ProdutoRepositoryPort;
import com.fiap.restaurante.application.port.output.RestauranteRepositoryPort;
import com.fiap.restaurante.application.usecase.CreateProdutoUseCase;
import com.fiap.restaurante.application.usecase.CreateRestauranteUseCase;
import com.fiap.restaurante.application.usecase.DeleteProdutoUseCase;
import com.fiap.restaurante.application.usecase.FindProdutoUseCase;
import com.fiap.restaurante.application.usecase.FindRestauranteUseCase;
import com.fiap.restaurante.application.usecase.ToggleProdutoPublicacaoUseCase;
import com.fiap.restaurante.application.usecase.UpdateProdutoUseCase;
import com.fiap.restaurante.application.usecase.UpdateRestauranteUseCase;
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
     * Cria o bean do caso de uso de criacao de restaurante.
     *
     * @param restauranteRepository porta de repositorio de restaurantes
     * @return instancia do caso de uso
     */
    @Bean
    public CreateRestaurantePort createRestaurantePort(RestauranteRepositoryPort restauranteRepository) {
        return new CreateRestauranteUseCase(restauranteRepository);
    }

    /**
     * Cria o bean do caso de uso de atualizacao de restaurante.
     *
     * @param restauranteRepository porta de repositorio de restaurantes
     * @return instancia do caso de uso
     */
    @Bean
    public UpdateRestaurantePort updateRestaurantePort(RestauranteRepositoryPort restauranteRepository) {
        return new UpdateRestauranteUseCase(restauranteRepository);
    }

    /**
     * Cria o bean do caso de uso de consulta de restaurantes.
     *
     * @param restauranteRepository porta de repositorio de restaurantes
     * @return instancia do caso de uso
     */
    @Bean
    public FindRestaurantePort findRestaurantePort(RestauranteRepositoryPort restauranteRepository) {
        return new FindRestauranteUseCase(restauranteRepository);
    }

    /**
     * Cria o bean do caso de uso de criacao de produto.
     *
     * @param produtoRepository     porta de repositorio de produtos
     * @param restauranteRepository porta de repositorio de restaurantes
     * @return instancia do caso de uso
     */
    @Bean
    public CreateProdutoPort createProdutoPort(ProdutoRepositoryPort produtoRepository,
                                               RestauranteRepositoryPort restauranteRepository) {
        return new CreateProdutoUseCase(produtoRepository, restauranteRepository);
    }

    /**
     * Cria o bean do caso de uso de atualizacao de produto.
     *
     * @param produtoRepository     porta de repositorio de produtos
     * @param restauranteRepository porta de repositorio de restaurantes
     * @return instancia do caso de uso
     */
    @Bean
    public UpdateProdutoPort updateProdutoPort(ProdutoRepositoryPort produtoRepository,
                                               RestauranteRepositoryPort restauranteRepository) {
        return new UpdateProdutoUseCase(produtoRepository, restauranteRepository);
    }

    /**
     * Cria o bean do caso de uso de publicar/despublicar produto.
     *
     * @param produtoRepository     porta de repositorio de produtos
     * @param restauranteRepository porta de repositorio de restaurantes
     * @return instancia do caso de uso
     */
    @Bean
    public ToggleProdutoPublicacaoPort toggleProdutoPublicacaoPort(ProdutoRepositoryPort produtoRepository,
                                                                    RestauranteRepositoryPort restauranteRepository) {
        return new ToggleProdutoPublicacaoUseCase(produtoRepository, restauranteRepository);
    }

    /**
     * Cria o bean do caso de uso de consulta de produtos.
     *
     * @param produtoRepository porta de repositorio de produtos
     * @return instancia do caso de uso
     */
    @Bean
    public FindProdutoPort findProdutoPort(ProdutoRepositoryPort produtoRepository) {
        return new FindProdutoUseCase(produtoRepository);
    }

    /**
     * Cria o bean do caso de uso de exclusao logica de produto.
     *
     * @param produtoRepository     porta de repositorio de produtos
     * @param restauranteRepository porta de repositorio de restaurantes
     * @return instancia do caso de uso
     */
    @Bean
    public DeleteProdutoPort deleteProdutoPort(ProdutoRepositoryPort produtoRepository,
                                               RestauranteRepositoryPort restauranteRepository) {
        return new DeleteProdutoUseCase(produtoRepository, restauranteRepository);
    }
}
