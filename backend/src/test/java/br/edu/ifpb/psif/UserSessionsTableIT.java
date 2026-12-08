package br.edu.ifpb.psif;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integracao das restricoes da tabela de sessoes.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class UserSessionsTableIT {

    private static final String INSERT_SESSION =
            "INSERT INTO user_sessions (user_id, refresh_token_hash) VALUES (?, ?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateActiveSessionWithCurrentActivity() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "TEACHER", "sessao@ifpb.edu.br");

        jdbcTemplate.update(INSERT_SESSION, userId, "hash-1");

        Boolean active = jdbcTemplate.queryForObject(
                "SELECT revoked_at IS NULL AND revocation_reason IS NULL AND last_activity_at IS NOT NULL "
                        + "FROM user_sessions WHERE user_id = ?",
                Boolean.class,
                userId);

        assertThat(active).isTrue();
    }

    @Test
    void shouldRejectDuplicateRefreshTokenHash() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "TEACHER", "sessao@ifpb.edu.br");
        jdbcTemplate.update(INSERT_SESSION, userId, "hash-1");

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_SESSION, userId, "hash-1"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectRevocationReasonWithoutRevokedAt() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "TEACHER", "sessao@ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO user_sessions (user_id, refresh_token_hash, revocation_reason) VALUES (?, 'hash-1', 'LOGOUT')",
                userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownRevocationReason() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "TEACHER", "sessao@ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO user_sessions (user_id, refresh_token_hash, revoked_at, revocation_reason) "
                        + "VALUES (?, 'hash-1', now(), 'UNKNOWN')",
                userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAcceptRevokedSessionWithReason() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "TEACHER", "sessao@ifpb.edu.br");

        int rows = jdbcTemplate.update(
                "INSERT INTO user_sessions (user_id, refresh_token_hash, revoked_at, revocation_reason) "
                        + "VALUES (?, 'hash-1', now(), 'LOGOUT')",
                userId);

        assertThat(rows).isEqualTo(1);
    }

    @Test
    void shouldRejectSessionForUnknownUser() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_SESSION, UUID.randomUUID(), "hash-1"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
