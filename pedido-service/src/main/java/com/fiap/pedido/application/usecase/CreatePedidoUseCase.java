package com.fiap.pedido.application.usecase;

import com.fiap.pedido.application.dto.CreatePedidoCommand;
import com.fiap.pedido.application.dto.ItemCommand;
import com.fiap.pedido.application.dto.ItemPedidoResponse;
import com.fiap.pedido.application.dto.PedidoResponse;
import com.fiap.pedido.application.dto.ProdutoInfo;
import com.fiap.pedido.application.port.input.CreatePedidoPort;
import com.fiap.pedido.application.port.output.CardapioValidatorPort;
import com.fiap.pedido.application.port.output.PedidoRepositoryPort;
import com.fiap.pedido.domain.entity.ItemPedido;
import com.fiap.pedido.domain.entity.Pedido;
import com.fiap.pedido.domain.exception.DomainException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Caso de uso para criacao de pedidos.
 *
 * <p>Valida os produtos no cardapio do restaurante, cria o pedido com os itens
 * e calcula o valor total.</p>
 *
 * @author Danilo Fernando
 */
public class CreatePedidoUseCase implements CreatePedidoPort {

    private final PedidoRepositoryPort pedidoRepository;
    private final CardapioValidatorPort cardapioValidator;

    /**
     * Cria uma nova instancia do caso de uso.
     *
     * @param pedidoRepository  porta de repositorio de pedidos
     * @param cardapioValidator porta de validacao de cardapio
     */
    public CreatePedidoUseCase(PedidoRepositoryPort pedidoRepository,
                               CardapioValidatorPort cardapioValidator) {
        this.pedidoRepository = pedidoRepository;
        this.cardapioValidator = cardapioValidator;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PedidoResponse execute(CreatePedidoCommand command, UUID clienteId) {
        List<UUID> produtoIds = command.itens().stream()
                .map(ItemCommand::produtoId)
                .toList();

        List<ProdutoInfo> produtos = cardapioValidator.validateProdutos(command.restauranteId(), produtoIds);

        Map<UUID, ProdutoInfo> produtoMap = produtos.stream()
                .collect(Collectors.toMap(ProdutoInfo::produtoId, p -> p));

        List<ItemPedido> itens = command.itens().stream()
                .map(itemCmd -> {
                    ProdutoInfo info = produtoMap.get(itemCmd.produtoId());
                    if (info == null) {
                        throw new DomainException("Produto nao encontrado no cardapio: " + itemCmd.produtoId());
                    }
                    return new ItemPedido(itemCmd.produtoId(), info.nome(), itemCmd.quantidade(), info.preco());
                })
                .toList();

        Pedido pedido = new Pedido(clienteId, command.restauranteId(), itens);
        Pedido saved = pedidoRepository.save(pedido);

        return toResponse(saved);
    }

    private PedidoResponse toResponse(Pedido pedido) {
        List<ItemPedidoResponse> itensResponse = pedido.getItens().stream()
                .map(item -> new ItemPedidoResponse(
                        item.getId(),
                        item.getProdutoId(),
                        item.getNomeProduto(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.calcularSubtotal()
                ))
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getClienteId(),
                pedido.getRestauranteId(),
                itensResponse,
                pedido.getStatus().name(),
                pedido.getValorTotal(),
                pedido.getCreatedAt()
        );
    }
}
