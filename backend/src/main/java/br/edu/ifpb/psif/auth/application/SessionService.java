package br.edu.ifpb.psif.auth.application;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.auth.domain.RevocationReason;
import br.edu.ifpb.psif.auth.domain.UserSession;
import br.edu.ifpb.psif.auth.domain.UserSessionRepository;
import br.edu.ifpb.psif.auth.infrastructure.AuthProperties;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;
import br.edu.ifpb.psif.users.domain.UserStatus;
import br.edu.ifpb.psif.users.infrastructure.GuardianAccessRepository;

/**
 * Cria, valida e encerra sessões persistidas no servidor.
 */
@Service
public class SessionService {

    private static final int REFRESH_TOKEN_BYTES = 32;

    private final UserSessionRepository sessions;
    private final UserRepository users;
    private final GuardianAccessRepository guardianAccess;
    private final AccessTokenService accessTokens;
    private final AuthProperties properties;
    private final SecureRandom random = new SecureRandom();

    /**
     * Cria o serviço de sessões.
     *
     * @param sessions acesso às sessões
     * @param users acesso às contas
     * @param guardianAccess consulta de acesso do responsável
     * @param accessTokens emissor do token de acesso
     * @param properties configuração de autenticação
     */
    public SessionService(
            UserSessionRepository sessions,
            UserRepository users,
            GuardianAccessRepository guardianAccess,
            AccessTokenService accessTokens,
            AuthProperties properties) {
        this.sessions = sessions;
        this.users = users;
        this.guardianAccess = guardianAccess;
        this.accessTokens = accessTokens;
        this.properties = properties;
    }

    /**
     * Cria uma sessão ativa e emite o par de tokens.
     *
     * @param user conta autenticada
     * @return os tokens da nova sessão
     */
    @Transactional
    public SessionTokens create(User user) {
        Instant now = Instant.now();
        String refreshToken = newRefreshToken();
        UserSession session = sessions.save(
                UserSession.create(user.getId(), hash(refreshToken), now));
        String accessToken = accessTokens.issue(user.getId(), session.getId());

        return new SessionTokens(accessToken, refreshToken, session.getId());
    }

    /**
     * Renova o acesso rotacionando o refresh token.
     *
     * @param refreshToken refresh token recebido
     * @return os novos tokens
     * @throws AuthFailureException quando a sessão não está mais válida
     */
    @Transactional(noRollbackFor = AuthFailureException.class)
    public SessionTokens refresh(String refreshToken) {
        Instant now = Instant.now();
        UserSession session = sessions.findActiveByRefreshTokenHashForUpdate(hash(refreshToken))
                .orElseThrow(() -> new AuthFailureException(AuthFailure.SESSION_ENDED));

        if (session.isExpired(now, properties.inactivityTimeout())) {
            session.revoke(RevocationReason.INACTIVITY, now);
            throw new AuthFailureException(AuthFailure.SESSION_ENDED);
        }

        User user = users.findById(session.getUserId())
                .orElseThrow(() -> new AuthFailureException(AuthFailure.SESSION_ENDED));

        if (!hasAccess(user)) {
            session.revoke(RevocationReason.ACCOUNT_DISABLED, now);
            throw new AuthFailureException(AuthFailure.ACCOUNT_DISABLED);
        }

        String nextRefreshToken = newRefreshToken();
        session.rotate(hash(nextRefreshToken), now);
        String accessToken = accessTokens.issue(user.getId(), session.getId());

        return new SessionTokens(accessToken, nextRefreshToken, session.getId());
    }

    /**
     * Valida a sessão da requisição e atualiza a última atividade.
     *
     * @param claims identificadores do token de acesso
     * @return a conta e a sessão válidas
     * @throws AuthFailureException quando a sessão foi encerrada ou o acesso foi desativado
     */
    @Transactional(noRollbackFor = AuthFailureException.class)
    public SessionAuthentication authenticate(TokenClaims claims) {
        Instant now = Instant.now();
        UserSession session = sessions.findById(claims.sessionId())
                .orElseThrow(() -> new AuthFailureException(AuthFailure.SESSION_ENDED));

        if (session.isRevoked()) {
            throw new AuthFailureException(AuthFailure.SESSION_ENDED);
        }

        if (session.isExpired(now, properties.inactivityTimeout())) {
            session.revoke(RevocationReason.INACTIVITY, now);
            throw new AuthFailureException(AuthFailure.SESSION_ENDED);
        }

        User user = users.findById(claims.userId())
                .orElseThrow(() -> new AuthFailureException(AuthFailure.SESSION_ENDED));

        if (!hasAccess(user)) {
            session.revoke(RevocationReason.ACCOUNT_DISABLED, now);
            throw new AuthFailureException(AuthFailure.ACCOUNT_DISABLED);
        }

        touchIfNeeded(session, now);

        return new SessionAuthentication(user, session);
    }

    /**
     * Encerra a sessão corrente.
     *
     * @param sessionId sessão a encerrar
     */
    @Transactional
    public void logout(UUID sessionId) {
        sessions.findById(sessionId).ifPresent(session -> session.revoke(RevocationReason.LOGOUT, Instant.now()));
    }

    /**
     * Encerra as demais sessões ativas do usuário, preservando a sessão corrente.
     *
     * @param userId conta consultada
     * @param currentSessionId sessão preservada
     * @return quantidade de sessões encerradas
     */
    @Transactional
    public int revokeOtherSessions(UUID userId, UUID currentSessionId) {
        return sessions.revokeOthers(userId, currentSessionId, Instant.now(), RevocationReason.OTHER_SESSIONS);
    }

    /**
     * Encerra todas as sessões ativas do usuário.
     *
     * @param userId conta consultada
     * @param reason motivo do encerramento
     * @return quantidade de sessões encerradas
     */
    @Transactional
    public int revokeAllSessions(UUID userId, RevocationReason reason) {
        return sessions.revokeAll(userId, Instant.now(), reason);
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

    private void touchIfNeeded(UserSession session, Instant now) {
        Duration sinceLastActivity = Duration.between(session.getLastActivityAt(), now);

        if (sinceLastActivity.compareTo(properties.activityUpdateInterval()) >= 0) {
            session.touch(now);
        }
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        random.nextBytes(bytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String refreshToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(refreshToken.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 não está disponível.", exception);
        }
    }
}
