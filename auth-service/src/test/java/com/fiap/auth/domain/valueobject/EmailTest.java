package com.fiap.auth.domain.valueobject;

import com.fiap.auth.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios para o value object {@link Email}.
 *
 * @author Danilo Fernando
 */
class EmailTest {

    @Test
    @DisplayName("Deve criar email com formato valido")
    void deveCriarEmailComFormatoValido() {
        Email email = new Email("usuario@dominio.com");

        assertThat(email.valor()).isEqualTo("usuario@dominio.com");
    }

    @Test
    @DisplayName("Deve falhar ao criar email com formato invalido")
    void deveFalharAoCriarEmailComFormatoInvalido() {
        assertThatThrownBy(() -> new Email("email-invalido"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Formato de email invalido");
    }

    @Test
    @DisplayName("Deve falhar ao criar email vazio")
    void deveFalharAoCriarEmailVazio() {
        assertThatThrownBy(() -> new Email(""))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Email nao pode ser vazio");
    }

    @Test
    @DisplayName("Deve falhar ao criar email nulo")
    void deveFalharAoCriarEmailNulo() {
        assertThatThrownBy(() -> new Email(null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Email nao pode ser vazio");
    }

    @Test
    @DisplayName("Deve falhar ao criar email sem dominio")
    void deveFalharAoCriarEmailSemDominio() {
        assertThatThrownBy(() -> new Email("usuario@"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Formato de email invalido");
    }
}
