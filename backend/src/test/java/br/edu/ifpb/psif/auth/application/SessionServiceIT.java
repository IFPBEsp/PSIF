package br.edu.ifpb.psif.auth.application;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.domain.RevocationReason;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integracao do ciclo de vida das sessoes no servidor.
 */
@SpringBootTest(properties = {
        "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
        "psif.auth.bootstrap.enabled=false"
})
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class SessionServiceIT {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    @Autowired
    private SessionService sessions;

    @Autowired
    private AccessTokenService accessTokens;

    @Autowired
    private UserRepository users;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    private UUID adminId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM user_sessions");
        jdbcTemplate.update("DELETE FROM guardian_access_authorizations");
        jdbcTemplate.update("DELETE FROM student_guardians");
        jdbcTemplate.update("DELETE FROM students");
        jdbcTemplate.update("DELETE FROM guardians");
        jdbcTemplate.update("DELETE FROM teachers");
        jdbcTemplate.update("DELETE FROM users");

        adminId = insertPsychopedagogue("admin@ifpb.edu.br");
    }

    @Test
    void shouldCreateSessionAndRotateRefreshToken() {
        User user = insertActiveUser("professor@ifpb.edu.br", UserRole.TEACHER);

        SessionTokens tokens = sessions.create(user);

        String storedHash = jdbcTemplate.queryForObject(
                "SELECT refresh_token_hash FROM user_sessions WHERE id = ?", String.class, tokens.sessionId());
        assertThat(storedHash).hasSize(64).isNotEqualTo(tokens.refreshToken());
        assertThat(accessTokens.decode(tokens.accessToken()).sessionId()).isEqualTo(tokens.sessionId());

        SessionTokens renewed = sessions.refresh(tokens.refreshToken());

        assertThat(renewed.refreshToken()).isNotNull().isNotEqualTo(tokens.refreshToken());
    }

    @Test
    void shouldTolerateConcurrentRefreshWithThePreviousToken() {
        User user = insertActiveUser("professor@ifpb.edu.br", UserRole.TEACHER);
        SessionTokens tokens = sessions.create(user);

        SessionTokens first = sessions.refresh(tokens.refreshToken());
        String rotatedHash = storedRefreshTokenHash(tokens.sessionId());

        SessionTokens concurrent = sessions.refresh(tokens.refreshToken());

        assertThat(concurrent.sessionId()).isEqualTo(tokens.sessionId());
        assertThat(concurrent.refreshToken())
                .as("a requisição concorrente não deve sobrescrever o refresh token já rotacionado")
                .isNull();
        assertThat(accessTokens.decode(concurrent.accessToken()).sessionId()).isEqualTo(tokens.sessionId());
        assertThat(storedRefreshTokenHash(tokens.sessionId()))
                .as("a sessão deve continuar com o token emitido na primeira rotação")
                .isEqualTo(rotatedHash);
        assertThat(first.refreshToken()).isNotEqualTo(tokens.refreshToken());
    }

    @Test
    void shouldRejectPreviousRefreshTokenAfterTheGracePeriod() {
        User user = insertActiveUser("professor@ifpb.edu.br", UserRole.TEACHER);
        SessionTokens tokens = sessions.create(user);
        sessions.refresh(tokens.refreshToken());

        jdbcTemplate.update(
                "UPDATE user_sessions SET previous_refresh_token_valid_until = now() - interval '1 second' "
                        + "WHERE id = ?",
                tokens.sessionId());

        assertThatThrownBy(() -> sessions.refresh(tokens.refreshToken()))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.SESSION_ENDED);
    }

    @Test
    void shouldExpireSessionAfterTwoHoursWithoutUse() {
        User user = insertActiveUser("professor@ifpb.edu.br", UserRole.TEACHER);
        SessionTokens tokens = sessions.create(user);
        expireSession(tokens.sessionId());

        assertThatThrownBy(() -> sessions.refresh(tokens.refreshToken()))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.SESSION_ENDED);

        assertThat(revocationReason(tokens.sessionId())).isEqualTo("INACTIVITY");
    }

    @Test
    void shouldEndSessionOnLogout() {
        User user = insertActiveUser("professor@ifpb.edu.br", UserRole.TEACHER);
        SessionTokens tokens = sessions.create(user);

        sessions.logout(tokens.sessionId());

        assertThatThrownBy(() -> sessions.authenticate(accessTokens.decode(tokens.accessToken())))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.SESSION_ENDED);
        assertThatThrownBy(() -> sessions.refresh(tokens.refreshToken()))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.SESSION_ENDED);
        assertThat(revocationReason(tokens.sessionId())).isEqualTo("LOGOUT");
    }

    @Test
    void shouldRevokeOtherSessionsKeepingCurrent() {
        User user = insertActiveUser("professor@ifpb.edu.br", UserRole.TEACHER);
        SessionTokens current = sessions.create(user);
        SessionTokens other = sessions.create(user);

        int revoked = sessions.revokeOtherSessions(user.getId(), current.sessionId());

        assertThat(revoked).isEqualTo(1);
        assertThat(revocationReason(other.sessionId())).isEqualTo("OTHER_SESSIONS");
        assertThat(revocationReason(current.sessionId())).isNull();
        assertThat(sessions.authenticate(accessTokens.decode(current.accessToken())).session().getId())
                .isEqualTo(current.sessionId());
    }

    @Test
    void shouldRevokeAllSessions() {
        User user = insertActiveUser("professor@ifpb.edu.br", UserRole.TEACHER);
        SessionTokens first = sessions.create(user);
        SessionTokens second = sessions.create(user);

        int revoked = sessions.revokeAllSessions(user.getId(), RevocationReason.ALL_SESSIONS);

        assertThat(revoked).isEqualTo(2);
        assertThat(revocationReason(first.sessionId())).isEqualTo("ALL_SESSIONS");
        assertThat(revocationReason(second.sessionId())).isEqualTo("ALL_SESSIONS");
    }

    @Test
    void shouldCutAccessOfInactiveUserOnNextRequest() {
        User user = insertActiveUser("psico@ifpb.edu.br", UserRole.PSYCHOPEDAGOGUE);
        SessionTokens tokens = sessions.create(user);
        jdbcTemplate.update("UPDATE users SET status = 'INACTIVE' WHERE id = ?", user.getId());
        entityManager.clear();

        assertThatThrownBy(() -> sessions.authenticate(accessTokens.decode(tokens.accessToken())))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.ACCOUNT_DISABLED);
        assertThat(revocationReason(tokens.sessionId())).isEqualTo("ACCOUNT_DISABLED");

        assertThatThrownBy(() -> sessions.authenticate(accessTokens.decode(tokens.accessToken())))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.ACCOUNT_DISABLED);
        assertThatThrownBy(() -> sessions.refresh(tokens.refreshToken()))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.ACCOUNT_DISABLED);
    }

    @Test
    void shouldCutAccessOfDeactivatedTeacherOnNextRequest() {
        User user = insertActiveUser("professor@ifpb.edu.br", UserRole.TEACHER);
        SessionTokens tokens = sessions.create(user);
        jdbcTemplate.update("UPDATE teachers SET status = 'INACTIVE' WHERE user_id = ?", user.getId());
        entityManager.clear();

        assertThatThrownBy(() -> sessions.authenticate(accessTokens.decode(tokens.accessToken())))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.ACCOUNT_DISABLED);
        assertThat(revocationReason(tokens.sessionId())).isEqualTo("ACCOUNT_DISABLED");
    }

    @Test
    void shouldCutAccessOfStudentWithInactiveRecordOnNextRequest() {
        UUID studentId = insertStudent("aluno@academico.ifpb.edu.br", LocalDate.now(SAO_PAULO).minusYears(16));
        UUID userId = jdbcTemplate.queryForObject(
                "SELECT user_id FROM students WHERE id = ?", UUID.class, studentId);
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());
        jdbcTemplate.update("UPDATE students SET status = 'INACTIVE' WHERE id = ?", studentId);
        entityManager.clear();

        assertThatThrownBy(() -> sessions.authenticate(accessTokens.decode(tokens.accessToken())))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.ACCOUNT_DISABLED);
        assertThat(revocationReason(tokens.sessionId())).isEqualTo("ACCOUNT_DISABLED");
    }

    @Test
    void shouldAllowGuardianWithActiveStudentUnderEighteen() {
        UUID guardianId = insertGuardianAccount("responsavel@email.com");
        UUID studentId = insertStudent("aluno@academico.ifpb.edu.br", LocalDate.now(SAO_PAULO).minusYears(15));
        link(studentId, guardianId);
        SessionTokens tokens = sessions.create(users.findById(guardianId).orElseThrow());

        assertThat(sessions.authenticate(accessTokens.decode(tokens.accessToken())).user().getId())
                .isEqualTo(guardianId);
    }

    @Test
    void shouldCutAccessOfGuardianWithoutEligibleStudent() {
        UUID guardianId = insertGuardianAccount("responsavel@email.com");
        UUID studentId = insertStudent("aluno@academico.ifpb.edu.br", LocalDate.now(SAO_PAULO).minusYears(19));
        link(studentId, guardianId);
        SessionTokens tokens = sessions.create(users.findById(guardianId).orElseThrow());

        assertThatThrownBy(() -> sessions.authenticate(accessTokens.decode(tokens.accessToken())))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.ACCOUNT_DISABLED);
    }

    @Test
    void shouldAllowGuardianOfAdultStudentWithAuthorization() {
        UUID guardianId = insertGuardianAccount("responsavel@email.com");
        UUID studentId = insertStudent("aluno@academico.ifpb.edu.br", LocalDate.now(SAO_PAULO).minusYears(19));
        link(studentId, guardianId);
        jdbcTemplate.update(
                "INSERT INTO guardian_access_authorizations (student_id, authorized_by) VALUES (?, ?)",
                studentId, adminId);
        SessionTokens tokens = sessions.create(users.findById(guardianId).orElseThrow());

        assertThat(sessions.authenticate(accessTokens.decode(tokens.accessToken())).user().getId())
                .isEqualTo(guardianId);
    }

    @Test
    void shouldCutAccessOfGuardianWithUnlinkedOrInactiveStudent() {
        UUID guardianId = insertGuardianAccount("responsavel@email.com");
        UUID unlinkedStudent = insertStudent("aluno1@academico.ifpb.edu.br", LocalDate.now(SAO_PAULO).minusYears(15));
        jdbcTemplate.update(
                "INSERT INTO student_guardians (student_id, guardian_id, linked_at, unlinked_at) "
                        + "VALUES (?, ?, now() - interval '1 month', now())",
                unlinkedStudent, guardianRowId(guardianId));
        SessionTokens tokens = sessions.create(users.findById(guardianId).orElseThrow());

        assertThatThrownBy(() -> sessions.authenticate(accessTokens.decode(tokens.accessToken())))
                .isInstanceOf(AuthFailureException.class)
                .extracting(exception -> ((AuthFailureException) exception).getFailure())
                .isEqualTo(AuthFailure.ACCOUNT_DISABLED);
    }

    private User insertActiveUser(String email, UserRole role) {
        String jobTitle = role == UserRole.PSYCHOPEDAGOGUE ? "Psicopedagoga" : null;
        User user = User.createAwaitingFirstAccess("Pessoa Teste", email, "{bcrypt}hash", role, jobTitle);
        User saved = users.save(user);

        if (role == UserRole.TEACHER) {
            jdbcTemplate.update("INSERT INTO teachers (user_id) VALUES (?)", saved.getId());
        }

        return saved;
    }

    private UUID insertPsychopedagogue(String email) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, job_title, status, first_access_completed_at) "
                        + "VALUES ('Ana', ?, '{bcrypt}hash', 'PSYCHOPEDAGOGUE', 'Psicopedagoga', 'ACTIVE', now()) RETURNING id",
                UUID.class, email);
    }

    private UUID insertGuardianAccount(String email) {
        UUID userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, status, first_access_completed_at) "
                        + "VALUES ('Responsavel', ?, '{bcrypt}hash', 'GUARDIAN', 'ACTIVE', now()) RETURNING id",
                UUID.class, email);
        jdbcTemplate.update(
                "INSERT INTO guardians (user_id, name, relationship, phone) VALUES (?, 'Responsavel', 'MOTHER', '(83) 99999-0000')",
                userId);

        return userId;
    }

    private UUID insertStudent(String email, LocalDate birthDate) {
        UUID userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, status, first_access_completed_at) "
                        + "VALUES ('Aluno', ?, '{bcrypt}hash', 'STUDENT', 'ACTIVE', now()) RETURNING id",
                UUID.class, email);

        return jdbcTemplate.queryForObject(
                "INSERT INTO students (user_id, birth_date, city) VALUES (?, ?, 'Esperanca') RETURNING id",
                UUID.class, userId, birthDate);
    }

    private void link(UUID studentId, UUID guardianUserId) {
        jdbcTemplate.update("INSERT INTO student_guardians (student_id, guardian_id) VALUES (?, ?)",
                studentId, guardianRowId(guardianUserId));
    }

    private UUID guardianRowId(UUID guardianUserId) {
        return jdbcTemplate.queryForObject(
                "SELECT id FROM guardians WHERE user_id = ?", UUID.class, guardianUserId);
    }

    private void expireSession(UUID sessionId) {
        jdbcTemplate.update(
                "UPDATE user_sessions SET last_activity_at = now() - interval '2 hours 1 minute' WHERE id = ?",
                sessionId);
        entityManager.clear();
    }

    private String revocationReason(UUID sessionId) {
        return jdbcTemplate.queryForObject(
                "SELECT revocation_reason FROM user_sessions WHERE id = ?", String.class, sessionId);
    }

    private String storedRefreshTokenHash(UUID sessionId) {
        return jdbcTemplate.queryForObject(
                "SELECT refresh_token_hash FROM user_sessions WHERE id = ?", String.class, sessionId);
    }
}
