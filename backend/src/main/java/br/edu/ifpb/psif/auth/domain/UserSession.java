package br.edu.ifpb.psif.auth.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Sessão autenticada persistida no servidor, com o hash do refresh token e a última atividade.
 */
@Entity
@Table(name = "user_sessions")
public class UserSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "refresh_token_hash", nullable = false, length = 64)
    private String refreshTokenHash;

    @Column(name = "previous_refresh_token_hash", length = 64)
    private String previousRefreshTokenHash;

    @Column(name = "previous_refresh_token_valid_until")
    private Instant previousRefreshTokenValidUntil;

    @Column(name = "last_activity_at", nullable = false)
    private Instant lastActivityAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "revocation_reason", length = 30)
    private RevocationReason revocationReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /**
     * Construtor exigido pelo JPA.
     */
    protected UserSession() {
    }

    /**
     * Cria uma sessão ativa para o usuário.
     *
     * @param userId conta autenticada
     * @param refreshTokenHash hash SHA-256 do refresh token
     * @param now instante da criação
     * @return a sessão criada
     */
    public static UserSession create(UUID userId, String refreshTokenHash, Instant now) {
        UserSession session = new UserSession();
        session.userId = userId;
        session.refreshTokenHash = refreshTokenHash;
        session.lastActivityAt = now;
        session.createdAt = now;
        return session;
    }

    /**
     * Indica se a sessão foi encerrada.
     *
     * @return verdadeiro quando existe instante de revogação
     */
    public boolean isRevoked() {
        return revokedAt != null;
    }

    /**
     * Indica se a sessão passou do limite de inatividade.
     *
     * @param now instante atual
     * @param inactivityTimeout janela máxima sem uso
     * @return verdadeiro quando o limite foi atingido
     */
    public boolean isExpired(Instant now, Duration inactivityTimeout) {
        return !now.isBefore(lastActivityAt.plus(inactivityTimeout));
    }

    /**
     * Registra atividade na sessão.
     *
     * @param now instante atual
     */
    public void touch(Instant now) {
        this.lastActivityAt = now;
    }

    /**
     * Rotaciona o refresh token da sessão, mantendo o anterior aceito por uma janela curta.
     * <p>
     * A janela cobre renovações concorrentes que saíram com o token antigo antes da primeira
     * rotação terminar.
     *
     * @param refreshTokenHash novo hash SHA-256
     * @param now instante atual
     * @param gracePeriod janela em que o token anterior continua aceito
     */
    public void rotate(String refreshTokenHash, Instant now, Duration gracePeriod) {
        this.previousRefreshTokenHash = this.refreshTokenHash;
        this.previousRefreshTokenValidUntil = now.plus(gracePeriod);
        this.refreshTokenHash = refreshTokenHash;
        this.lastActivityAt = now;
    }

    /**
     * Indica se o hash informado é o refresh token anterior e ainda está na janela de tolerância.
     *
     * @param refreshTokenHash hash SHA-256 recebido
     * @param now instante atual
     * @return verdadeiro quando o token anterior ainda pode ser trocado
     */
    public boolean acceptsPreviousRefreshToken(String refreshTokenHash, Instant now) {
        return previousRefreshTokenHash != null
                && previousRefreshTokenHash.equals(refreshTokenHash)
                && previousRefreshTokenValidUntil != null
                && now.isBefore(previousRefreshTokenValidUntil);
    }

    /**
     * Encerra a sessão com o motivo informado.
     *
     * @param reason motivo do encerramento
     * @param now instante do encerramento
     */
    public void revoke(RevocationReason reason, Instant now) {
        if (isRevoked()) {
            return;
        }

        this.revokedAt = now;
        this.revocationReason = reason;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getRefreshTokenHash() {
        return refreshTokenHash;
    }

    public Instant getLastActivityAt() {
        return lastActivityAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public RevocationReason getRevocationReason() {
        return revocationReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
