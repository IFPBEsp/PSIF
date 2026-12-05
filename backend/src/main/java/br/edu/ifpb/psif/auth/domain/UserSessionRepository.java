package br.edu.ifpb.psif.auth.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acesso às sessões persistidas no servidor.
 */
public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {

    /**
     * Busca a sessão ativa pelo hash do refresh token, serializando renovações concorrentes.
     *
     * @param refreshTokenHash hash SHA-256 do refresh token
     * @return a sessão ativa, quando existir
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select session from UserSession session "
            + "where session.refreshTokenHash = :refreshTokenHash and session.revokedAt is null")
    Optional<UserSession> findActiveByRefreshTokenHashForUpdate(@Param("refreshTokenHash") String refreshTokenHash);

    /**
     * Lista as sessões ativas do usuário.
     *
     * @param userId conta consultada
     * @return sessões ainda não revogadas
     */
    List<UserSession> findAllByUserIdAndRevokedAtIsNull(UUID userId);

    /**
     * Revoga todas as sessões ativas do usuário, exceto a sessão corrente.
     *
     * @param userId conta consultada
     * @param currentSessionId sessão preservada
     * @param now instante da revogação
     * @param reason motivo da revogação
     * @return quantidade de sessões revogadas
     */
    @Modifying
    @Query("update UserSession session set session.revokedAt = :now, session.revocationReason = :reason "
            + "where session.userId = :userId and session.id <> :currentSessionId and session.revokedAt is null")
    int revokeOthers(
            @Param("userId") UUID userId,
            @Param("currentSessionId") UUID currentSessionId,
            @Param("now") Instant now,
            @Param("reason") RevocationReason reason);

    /**
     * Revoga todas as sessões ativas do usuário.
     *
     * @param userId conta consultada
     * @param now instante da revogação
     * @param reason motivo da revogação
     * @return quantidade de sessões revogadas
     */
    @Modifying
    @Query("update UserSession session set session.revokedAt = :now, session.revocationReason = :reason "
            + "where session.userId = :userId and session.revokedAt is null")
    int revokeAll(
            @Param("userId") UUID userId,
            @Param("now") Instant now,
            @Param("reason") RevocationReason reason);
}
