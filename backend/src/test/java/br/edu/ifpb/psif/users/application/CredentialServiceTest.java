package br.edu.ifpb.psif.users.application;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import br.edu.ifpb.psif.auth.application.PasswordPolicy;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserStatus;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios das regras de redefinicao de credencial.
 */
class CredentialServiceTest {

    private static final String TYPED_PASSWORD = "Senha@123";

    private static final String HASH = "{bcrypt}novo-hash";

    private UserRepository users;
    private PasswordEncoder passwordEncoder;
    private SessionRevoker sessions;
    private CredentialService credentials;

    private UUID requesterId;
    private UUID targetId;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        sessions = mock(SessionRevoker.class);
        credentials = new CredentialService(users, passwordEncoder, sessions);
        requesterId = UUID.randomUUID();
        targetId = UUID.randomUUID();
    }

    @Test
    void shouldStoreOnlyTheHashAndReturnTheTypedPassword() {
        User target = activeUser();
        when(users.findById(targetId)).thenReturn(Optional.of(target));
        when(passwordEncoder.encode(TYPED_PASSWORD)).thenReturn(HASH);

        String password = credentials.resetPassword(requesterId, targetId, TYPED_PASSWORD);

        assertThat(password).isEqualTo(TYPED_PASSWORD);
        assertThat(target.getPasswordHash()).isEqualTo(HASH).isNotEqualTo(TYPED_PASSWORD);
        assertThat(target.getStatus()).isEqualTo(UserStatus.AWAITING_FIRST_ACCESS);
        assertThat(target.getFirstAccessCompletedAt()).isNull();
        verify(sessions).revokeAll(targetId);
    }

    @Test
    void shouldGeneratePasswordWhenNoneIsInformed() {
        User target = activeUser();
        when(users.findById(targetId)).thenReturn(Optional.of(target));
        when(passwordEncoder.encode(any(String.class))).thenReturn(HASH);

        String password = credentials.resetPassword(requesterId, targetId, "   ");

        assertThat(PasswordPolicy.isValid(password)).isTrue();
        assertThat(password).hasSize(ProvisionalPasswordGenerator.LENGTH);
        assertThat(target.getPasswordHash()).isEqualTo(HASH);
        verify(sessions).revokeAll(targetId);
    }

    @Test
    void shouldRejectTypedPasswordOutsidePolicyWithoutChangingCredential() {
        User target = activeUser();
        String originalHash = target.getPasswordHash();
        when(users.findById(targetId)).thenReturn(Optional.of(target));

        assertThatThrownBy(() -> credentials.resetPassword(requesterId, targetId, "curta"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("A senha deve ter no mínimo 8 caracteres, com letras e números.");

        assertThat(target.getPasswordHash()).isEqualTo(originalHash);
        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(sessions);
    }

    @Test
    void shouldRejectInactiveAccountWithReactivationGuidance() {
        User target = activeUser();
        ReflectionTestUtils.setField(target, "status", UserStatus.INACTIVE);
        when(users.findById(targetId)).thenReturn(Optional.of(target));

        assertThatThrownBy(() -> credentials.resetPassword(requesterId, targetId, TYPED_PASSWORD))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Reative a conta antes de redefinir a senha.");

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(sessions);
    }

    @Test
    void shouldRejectSelfResetThroughThirdPartyFlow() {
        User target = activeUser();
        when(users.findById(targetId)).thenReturn(Optional.of(target));

        assertThatThrownBy(() -> credentials.resetPassword(targetId, targetId, TYPED_PASSWORD))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Minha conta");

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(sessions);
    }

    @Test
    void shouldRejectUnknownTarget() {
        when(users.findById(targetId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> credentials.resetPassword(requesterId, targetId, TYPED_PASSWORD))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Usuário não encontrado.");

        verify(passwordEncoder, never()).encode(any(String.class));
        verifyNoInteractions(sessions);
    }

    private User activeUser() {
        User user = User.createAwaitingFirstAccess(
                "Pessoa Teste", "pessoa@ifpb.edu.br", "{bcrypt}antigo", UserRole.TEACHER, null);
        ReflectionTestUtils.setField(user, "status", UserStatus.ACTIVE);
        ReflectionTestUtils.setField(user, "firstAccessCompletedAt", Instant.now());
        ReflectionTestUtils.setField(user, "id", targetId);

        return user;
    }
}
