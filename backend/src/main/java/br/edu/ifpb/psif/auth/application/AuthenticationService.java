package br.edu.ifpb.psif.auth.application;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.edu.ifpb.psif.shared.error.UnauthorizedException;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.infrastructure.AccountAccessRepository;

/**
 * Autentica credenciais e cria a sessão correspondente.
 */
@Service
public class AuthenticationService {

    private static final String INVALID_CREDENTIALS_DETAIL = "E-mail ou senha inválidos.";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AccountAccessRepository accountAccess;
    private final SessionService sessions;
    private final String unknownUserPasswordHash;

    /**
     * Cria o serviço de autenticação.
     *
     * @param users acesso às contas
     * @param passwordEncoder verificador de senha
     * @param accountAccess consulta de acesso da conta
     * @param sessions serviço de sessões
     */
    public AuthenticationService(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            AccountAccessRepository accountAccess,
            SessionService sessions) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.accountAccess = accountAccess;
        this.sessions = sessions;
        this.unknownUserPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    /**
     * Autentica a conta e cria uma sessão ativa.
     * <p>
     * E-mail inexistente, senha incorreta, conta inativa e perfil sem acesso elegível recebem a
     * mesma resposta genérica. O bcrypt roda também para o e-mail inexistente, contra um hash
     * descartável, para que o tempo de resposta não revele quais e-mails têm conta.
     *
     * @param email e-mail informado
     * @param password senha informada
     * @return os tokens da nova sessão
     * @throws UnauthorizedException quando as credenciais ou o acesso não são válidos
     */
    public SessionTokens login(String email, String password) {
        User user = users.findByEmailIgnoreCase(email.trim()).orElse(null);
        String passwordHash = user == null ? unknownUserPasswordHash : user.getPasswordHash();

        if (!passwordMatches(password, passwordHash) || user == null || !accountAccess.hasAccess(user)) {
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

    private static UnauthorizedException invalidCredentials() {
        return new UnauthorizedException(INVALID_CREDENTIALS_DETAIL);
    }
}
