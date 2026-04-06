package com.fiap.pagamento.domain.entity;

import com.fiap.pagamento.domain.exception.DomainException;
import com.fiap.pagamento.domain.valueobject.StatusPagamento;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios para a entidade de dominio {@link Pagamento}.
 *
 * @author Danilo Fernando
 */
class PagamentoTest {

    @Test
    @DisplayName("deveCriarPagamentoComSucesso")
    void deveCriarPagamentoComSucesso() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();
        BigDecimal valor = new BigDecimal("100.00");

        // Act
        Pagamento pagamento = new Pagamento(pedidoId, valor);

        // Assert
        assertThat(pagamento.getId()).isNotNull();
        assertThat(pagamento.getPedidoId()).isEqualTo(pedidoId);
        assertThat(pagamento.getValor()).isEqualByComparingTo(valor);
        assertThat(pagamento.getStatus()).isEqualTo(StatusPagamento.PENDENTE);
        assertThat(pagamento.getTentativas()).isZero();
        assertThat(pagamento.getMotivoFalha()).isNull();
        assertThat(pagamento.getCreatedAt()).isNotNull();
        assertThat(pagamento.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("deveLancarExcecaoQuandoPedidoIdNulo")
    void deveLancarExcecaoQuandoPedidoIdNulo() {
        // Arrange
        BigDecimal valor = new BigDecimal("100.00");

        // Act & Assert
        assertThatThrownBy(() -> new Pagamento(null, valor))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("pedidoId nao pode ser nulo");
    }

    @Test
    @DisplayName("deveLancarExcecaoQuandoValorZero")
    void deveLancarExcecaoQuandoValorZero() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> new Pagamento(pedidoId, BigDecimal.ZERO))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("valor deve ser maior que zero");
    }

    @Test
    @DisplayName("deveLancarExcecaoQuandoValorNegativo")
    void deveLancarExcecaoQuandoValorNegativo() {
        // Arrange
        UUID pedidoId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> new Pagamento(pedidoId, new BigDecimal("-10.00")))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("valor deve ser maior que zero");
    }

    @Test
    @DisplayName("deveAprovarPagamento")
    void deveAprovarPagamento() {
        // Arrange
        Pagamento pagamento = new Pagamento(UUID.randomUUID(), new BigDecimal("50.00"));
        pagamento.marcarComoPendente("Falha temporaria");

        // Act
        pagamento.aprovar();

        // Assert
        assertThat(pagamento.getStatus()).isEqualTo(StatusPagamento.APROVADO);
        assertThat(pagamento.getMotivoFalha()).isNull();
        assertThat(pagamento.isAprovado()).isTrue();
        assertThat(pagamento.isPendente()).isFalse();
    }

    @Test
    @DisplayName("deveMarcarComoPendente")
    void deveMarcarComoPendente() {
        // Arrange
        Pagamento pagamento = new Pagamento(UUID.randomUUID(), new BigDecimal("50.00"));
        String motivo = "Servico externo indisponivel";

        // Act
        pagamento.marcarComoPendente(motivo);

        // Assert
        assertThat(pagamento.getStatus()).isEqualTo(StatusPagamento.PENDENTE);
        assertThat(pagamento.getMotivoFalha()).isEqualTo(motivo);
        assertThat(pagamento.isPendente()).isTrue();
    }

    @Test
    @DisplayName("deveIncrementarTentativas")
    void deveIncrementarTentativas() {
        // Arrange
        Pagamento pagamento = new Pagamento(UUID.randomUUID(), new BigDecimal("50.00"));

        // Act
        pagamento.incrementarTentativas();
        pagamento.incrementarTentativas();

        // Assert
        assertThat(pagamento.getTentativas()).isEqualTo(2);
    }

    @Test
    @DisplayName("deveVerificarIsPendente")
    void deveVerificarIsPendente() {
        // Arrange
        Pagamento pagamento = new Pagamento(UUID.randomUUID(), new BigDecimal("50.00"));

        // Act & Assert
        assertThat(pagamento.isPendente()).isTrue();
        assertThat(pagamento.isAprovado()).isFalse();
    }
}
