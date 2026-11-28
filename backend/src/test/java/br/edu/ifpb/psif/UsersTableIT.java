package br.edu.ifpb.psif;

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
 * Testes de integracao das restricoes da tabela de usuarios.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class UsersTableIT {

    private static final String INSERT_WITHOUT_JOB_TITLE =
            "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, 'hash', ?)";

    private static final String INSERT_WITH_JOB_TITLE =
            "INSERT INTO users (name, email, password_hash, role, job_title) VALUES (?, ?, 'hash', ?, ?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateUserAwaitingFirstAccessByDefault() {
        jdbcTemplate.update(INSERT_WITHOUT_JOB_TITLE, "Maria Souza", "maria@ifpb.edu.br", "TEACHER");

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM users WHERE email = 'maria@ifpb.edu.br'", String.class);

        assertThat(status).isEqualTo("AWAITING_FIRST_ACCESS");
    }

    @Test
    void shouldRejectDuplicateEmailIgnoringCase() {
        jdbcTemplate.update(INSERT_WITHOUT_JOB_TITLE, "Maria Souza", "maria@ifpb.edu.br", "TEACHER");

        assertThatThrownBy(() -> jdbcTemplate.update(
                INSERT_WITHOUT_JOB_TITLE, "Outra Maria", "MARIA@IFPB.EDU.BR", "TEACHER"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownRole() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                INSERT_WITHOUT_JOB_TITLE, "Maria Souza", "maria@ifpb.edu.br", "ADMIN"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRequireJobTitleForPsychopedagogue() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                INSERT_WITHOUT_JOB_TITLE, "Ana Lima", "ana@ifpb.edu.br", "PSYCHOPEDAGOGUE"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAcceptPsychopedagogueWithJobTitle() {
        int rows = jdbcTemplate.update(
                INSERT_WITH_JOB_TITLE, "Ana Lima", "ana@ifpb.edu.br", "PSYCHOPEDAGOGUE", "Assistente estudantil");

        assertThat(rows).isEqualTo(1);
    }

    @Test
    void shouldRejectJobTitleForOtherRoles() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                INSERT_WITH_JOB_TITLE, "Maria Souza", "maria@ifpb.edu.br", "TEACHER", "Professora"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldKeepStatusBeforeInactiveOnlyForInactiveUsers() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO users (name, email, password_hash, role, status, status_before_inactive) "
                        + "VALUES ('Maria Souza', 'maria@ifpb.edu.br', 'hash', 'TEACHER', 'ACTIVE', 'ACTIVE')"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
