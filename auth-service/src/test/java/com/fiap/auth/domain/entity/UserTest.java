package com.fiap.auth.domain.entity;

import com.fiap.auth.domain.exception.DomainException;
import com.fiap.auth.domain.valueobject.Email;
import com.fiap.auth.domain.valueobject.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios para a entidade {@link User}.
 *
 * @author Danilo Fernando
 */
class UserTest {

    private static final UUID ID = UUID.randomUUID();
    private static final Email EMAIL = new Email("teste@email.com");
    private static final String NOME = "Usuario Teste";
    private static final String SENHA = "senhaCodificada";
    private static final Role ROLE = Role.CLIENTE;
    private static final LocalDateTime AGORA = LocalDateTime.now();

    @Test
    @DisplayName("Deve criar usuario com dados validos")
    void deveCriarUsuarioComDadosValidos() {
        User user = new User(ID, NOME, EMAIL, SENHA, ROLE, null, true, AGORA, AGORA);

        assertThat(user.obterIdUsuario()).isEqualTo(ID);
        assertThat(user.obterNome()).isEqualTo(NOME);
        assertThat(user.obterEmail()).isEqualTo(EMAIL);
        assertThat(user.obterRole()).isEqualTo(ROLE);
        assertThat(user.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Deve falhar ao criar usuario com nome em branco")
    void deveFalharAoCriarUsuarioComNomeEmBranco() {
        assertThatThrownBy(() -> new User(ID, "", EMAIL, SENHA, ROLE, null, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Nome nao pode ser vazio");
    }

    @Test
    @DisplayName("Deve falhar ao criar usuario com nome nulo")
    void deveFalharAoCriarUsuarioComNomeNulo() {
        assertThatThrownBy(() -> new User(ID, null, EMAIL, SENHA, ROLE, null, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Nome nao pode ser vazio");
    }

    @Test
    @DisplayName("Deve falhar ao criar usuario com email nulo")
    void deveFalharAoCriarUsuarioComEmailNulo() {
        assertThatThrownBy(() -> new User(ID, NOME, null, SENHA, ROLE, null, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Email nao pode ser nulo");
    }

    @Test
    @DisplayName("Deve falhar ao criar usuario com role nulo")
    void deveFalharAoCriarUsuarioComRoleNulo() {
        assertThatThrownBy(() -> new User(ID, NOME, EMAIL, SENHA, null, null, true, AGORA, AGORA))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Role nao pode ser nulo");
    }

    @Test
    @DisplayName("Deve desativar usuario")
    void deveDesativarUsuario() {
        User user = new User(ID, NOME, EMAIL, SENHA, ROLE, null, true, AGORA, AGORA);

        user.desativar();

        assertThat(user.isAtivo()).isFalse();
    }

    @Test
    @DisplayName("Deve ativar usuario")
    void deveAtivarUsuario() {
        User user = new User(ID, NOME, EMAIL, SENHA, ROLE, null, false, AGORA, AGORA);

        user.ativar();

        assertThat(user.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Deve atualizar dados do usuario")
    void deveAtualizarDadosDoUsuario() {
        User user = new User(ID, NOME, EMAIL, SENHA, ROLE, null, true, AGORA, AGORA);
        Email novoEmail = new Email("novo@email.com");

        user.atualizarDados("Novo Nome", novoEmail);

        assertThat(user.obterNome()).isEqualTo("Novo Nome");
        assertThat(user.obterEmail()).isEqualTo(novoEmail);
    }
}
