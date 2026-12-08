package br.edu.ifpb.psif.auth.application;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.edu.ifpb.psif.shared.error.UnauthorizedException;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;
import br.edu.ifpb.psif.users.infrastructure.AccountAccessRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios do login, com foco no custo de verificacao igual para conta existente ou nao.
 */
class AuthenticationServiceTest {

    private static final String PASSWORD = "Senha@123";

    private static final String DUMMY_HASH = "{bcrypt}hash-descartavel";

    private UserRepository users;
    private PasswordEncoder passwordEncoder;
    private AccountAccessRepository accountAccess;
    private SessionService sessions;
    private AuthenticationService authentication;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        accountAccess = mock(AccountAccessRepository.class);
        sessions = mock(SessionService.class);

        when(passwordEncoder.encode(anyString())).thenReturn(DUMMY_HASH);
        authentication = new AuthenticationService(users, passwordEncoder, accountAccess, sessions);
    }

    @Test
    void shouldRunPasswordCheckEvenWhenEmailDoesNotExist() {
        when(users.findByEmailIgnoreCase("ninguem@ifpb.edu.br")).thenReturn(Optional.empty());
        when(passwordEncoder.matches(PASSWORD, DUMMY_HASH)).thenReturn(false);

        assertThatThrownBy(() -> authentication.login("ninguem@ifpb.edu.br", PASSWORD))
                .isInstanceOf(UnauthorizedException.class);

        verify(passwordEncoder).matches(PASSWORD, DUMMY_HASH);
        verifyNoInteractions(accountAccess, sessions);
    }

    @Test
    void shouldAuthenticateExistingUserWithValidPasswordAndAccess() {
        User user = User.createAwaitingFirstAccess(
                "Pessoa Teste", "pessoa@ifpb.edu.br", "{bcrypt}hash", UserRole.PSYCHOPEDAGOGUE, "Psicopedagoga");
        SessionTokens tokens = new SessionTokens("access", "refresh", UUID.randomUUID());
        when(users.findByEmailIgnoreCase("pessoa@ifpb.edu.br")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, "{bcrypt}hash")).thenReturn(true);
        when(accountAccess.hasAccess(user)).thenReturn(true);
        when(sessions.create(user)).thenReturn(tokens);

        assertThat(authentication.login("pessoa@ifpb.edu.br", PASSWORD)).isEqualTo(tokens);
    }

    @Test
    void shouldRejectValidPasswordWhenProfileHasNoAccess() {
        User user = User.createAwaitingFirstAccess(
                "Pessoa Teste", "pessoa@ifpb.edu.br", "{bcrypt}hash", UserRole.TEACHER, null);
        when(users.findByEmailIgnoreCase("pessoa@ifpb.edu.br")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD, "{bcrypt}hash")).thenReturn(true);
        when(accountAccess.hasAccess(user)).thenReturn(false);

        assertThatThrownBy(() -> authentication.login("pessoa@ifpb.edu.br", PASSWORD))
                .isInstanceOf(UnauthorizedException.class);
    }
}
