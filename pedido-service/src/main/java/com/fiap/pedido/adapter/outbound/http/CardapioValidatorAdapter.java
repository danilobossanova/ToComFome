package com.fiap.pedido.adapter.outbound.http;

import com.fiap.pedido.application.dto.ProdutoInfo;
import com.fiap.pedido.application.port.output.CardapioValidatorPort;
import com.fiap.pedido.domain.exception.DomainException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adaptador de saida que valida produtos no cardapio do restaurante
 * via chamada HTTP ao restaurante-service.
 *
 * @author Danilo Fernando
 */
@Component
public class CardapioValidatorAdapter implements CardapioValidatorPort {

    private static final Logger log = LoggerFactory.getLogger(CardapioValidatorAdapter.class);

    private final RestTemplate restTemplate;
    private final String restauranteServiceUrl;

    /**
     * Cria uma nova instancia do adaptador.
     *
     * @param restTemplate         template REST para chamadas HTTP
     * @param restauranteServiceUrl URL base do restaurante-service
     */
    public CardapioValidatorAdapter(RestTemplate restTemplate,
                                     @Value("${restaurante.service.url}") String restauranteServiceUrl) {
        this.restTemplate = restTemplate;
        this.restauranteServiceUrl = restauranteServiceUrl;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<ProdutoInfo> validateProdutos(UUID restauranteId, List<UUID> produtoIds) {
        String url = restauranteServiceUrl + "/restaurantes/" + restauranteId + "/cardapio?size=100";

        try {
            log.info("Validando produtos no cardapio do restaurante: {}", restauranteId);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            Map<String, Object> body = response.getBody();
            if (body == null || body.get("content") == null) {
                throw new DomainException("Nenhum produto encontrado no cardapio do restaurante: " + restauranteId);
            }

            List<Map<String, Object>> produtos = (List<Map<String, Object>>) body.get("content");

            List<ProdutoInfo> produtosInfo = produtos.stream()
                    .filter(p -> produtoIds.contains(UUID.fromString(p.get("id").toString())))
                    .map(this::toProdutoInfo)
                    .toList();

            if (produtosInfo.size() != produtoIds.size()) {
                List<UUID> encontrados = produtosInfo.stream().map(ProdutoInfo::produtoId).toList();
                List<UUID> naoEncontrados = produtoIds.stream().filter(id -> !encontrados.contains(id)).toList();
                throw new DomainException("Produtos nao encontrados no cardapio: " + naoEncontrados);
            }

            log.info("Produtos validados com sucesso: {} itens", produtosInfo.size());
            return produtosInfo;

        } catch (RestClientException e) {
            log.error("Erro ao validar produtos no restaurante-service: {}", e.getMessage());
            throw new DomainException("Erro ao validar produtos no cardapio: " + e.getMessage());
        }
    }

    private ProdutoInfo toProdutoInfo(Map<String, Object> produto) {
        return new ProdutoInfo(
                UUID.fromString(produto.get("id").toString()),
                produto.get("nome").toString(),
                new BigDecimal(produto.get("preco").toString())
        );
    }
}
