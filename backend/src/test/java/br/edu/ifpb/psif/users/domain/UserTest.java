package br.edu.ifpb.psif.users.domain;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitarios das operacoes de dominio da conta de usuario.
 */
class UserTest {

    @Test
    void shouldReturnToAwaitingFirstAccessWhenPasswordIsReset() {
        User user = User.createAwaitingFirstAccess(
                "Pessoa Teste", "pessoa@ifpb.edu.br", "{bcrypt}antigo", UserRole.TEACHER, null);
        ReflectionTestUtils.setField(user, "status", UserStatus.ACTIVE);
        ReflectionTestUtils.setField(user, "firstAccessCompletedAt", Instant.now());

        user.resetPassword("{bcrypt}novo");

        assertThat(user.getPasswordHash()).isEqualTo("{bcrypt}novo");
        assertThat(user.getStatus()).isEqualTo(UserStatus.AWAITING_FIRST_ACCESS);
        assertThat(user.isAwaitingFirstAccess()).isTrue();
        assertThat(user.getFirstAccessCompletedAt()).isNull();
    }
}
