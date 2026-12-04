package br.edu.ifpb.psif.auth.application;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.edu.ifpb.psif.shared.error.UnauthorizedException;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;
import br.edu.ifpb.psif.users.domain.UserStatus;
import br.edu.ifpb.psif.users.infrastructure.GuardianAccessRepository;

/**
 * Autentica credenciais e cria a sessão correspondente.
 */
@Service
public class AuthenticationService {

    private static final String INVALID_CREDENTIALS_DETAIL = "E-mail ou senha inválidos.";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final GuardianAccessRepository guardianAccess;
    private final SessionService sessions;

    /**
     * Cria o serviço de autenticação.
     *
     * @param users acesso às contas
     * @param passwordEncoder verificador de senha
     * @param guardianAccess consulta de acesso do responsável
     * @param sessions serviço de sessões
     */
    public AuthenticationService(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            GuardianAccessRepository guardianAccess,
            SessionService sessions) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.guardianAccess = guardianAccess;
        this.sessions = sessions;
    }

    /**
     * Autentica a conta e cria uma sessão ativa.
     * <p>
     * E-mail inexistente, senha incorreta, conta inativa e responsável sem aluno elegível recebem a
     * mesma resposta genérica.
     *
     * @param email e-mail informado
     * @param password senha informada
     * @return os tokens da nova sessão
     * @throws UnauthorizedException quando as credenciais ou o acesso não são válidos
     */
    public SessionTokens login(String email, String password) {
        User user = users.findByEmailIgnoreCase(email.trim()).orElseThrow(AuthenticationService::invalidCredentials);

        if (!passwordMatches(password, user.getPasswordHash()) || !hasAccess(user)) {
            throw invalidCredentials();
        }

        return sessions.create(user);
    }

    private boolean passwordMatches(String password, String passwordHash) {
        try {
            return passwordEncoder.matches(password, passwordHash);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private boolean hasAccess(User user) {
        if (user.getStatus() == UserStatus.INACTIVE) {
            return false;
        }

        if (user.getRole() == UserRole.GUARDIAN) {
            return guardianAccess.hasAccess(user.getId());
        }

        return true;
    }

    private static UnauthorizedException invalidCredentials() {
        return new UnauthorizedException(INVALID_CREDENTIALS_DETAIL);
    }
}
