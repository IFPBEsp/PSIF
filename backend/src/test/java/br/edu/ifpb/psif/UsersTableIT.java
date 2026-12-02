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

    private static final String INSERT_ACTIVE_WITH_DATE =
            "INSERT INTO users (name, email, password_hash, role, status, first_access_completed_at) "
                    + "VALUES ('Maria Souza', 'maria@ifpb.edu.br', 'hash', 'TEACHER', 'ACTIVE', now())";

    private static final String INSERT_ACTIVE_WITHOUT_DATE =
            "INSERT INTO users (name, email, password_hash, role, status) "
                    + "VALUES ('Maria Souza', 'maria@ifpb.edu.br', 'hash', 'TEACHER', 'ACTIVE')";

    private static final String INSERT_AWAITING_WITH_DATE =
            "INSERT INTO users (name, email, password_hash, role, status, first_access_completed_at) "
                    + "VALUES ('Maria Souza', 'maria@ifpb.edu.br', 'hash', 'TEACHER', 'AWAITING_FIRST_ACCESS', now())";

    private static final String INSERT_INACTIVE_WITH_DATE =
            "INSERT INTO users (name, email, password_hash, role, status, first_access_completed_at) "
                    + "VALUES ('Maria Souza', 'maria@ifpb.edu.br', 'hash', 'GUARDIAN', 'INACTIVE', now())";

    private static final String INSERT_INACTIVE_WITHOUT_DATE =
            "INSERT INTO users (name, email, password_hash, role, status) "
                    + "VALUES ('Joao Souza', 'joao@ifpb.edu.br', 'hash', 'GUARDIAN', 'INACTIVE')";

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
    void shouldAcceptActiveUserWithFirstAccessDate() {
        int rows = jdbcTemplate.update(INSERT_ACTIVE_WITH_DATE);

        assertThat(rows).isEqualTo(1);
    }

    @Test
    void shouldRejectActiveUserWithoutFirstAccessDate() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_ACTIVE_WITHOUT_DATE))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectFirstAccessDateForUserAwaitingFirstAccess() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_AWAITING_WITH_DATE))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAcceptInactiveGuardianWithOrWithoutFirstAccessDate() {
        jdbcTemplate.update(INSERT_INACTIVE_WITH_DATE);
        jdbcTemplate.update(INSERT_INACTIVE_WITHOUT_DATE);

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM users WHERE status = 'INACTIVE'", Integer.class);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldRejectInactiveTeacherBecauseInactivationLivesInTeachersTable() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO users (name, email, password_hash, role, status) "
                        + "VALUES ('Maria Souza', 'maria@ifpb.edu.br', 'hash', 'TEACHER', 'INACTIVE')"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectInactiveStudentBecauseInactivationLivesInStudentsTable() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO users (name, email, password_hash, role, status) "
                        + "VALUES ('Joao Souza', 'joao@academico.ifpb.edu.br', 'hash', 'STUDENT', 'INACTIVE')"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAcceptInactivePsychopedagogue() {
        int rows = jdbcTemplate.update(
                "INSERT INTO users (name, email, password_hash, role, job_title, status) "
                        + "VALUES ('Ana Lima', 'ana@ifpb.edu.br', 'hash', 'PSYCHOPEDAGOGUE', 'Assistente estudantil', 'INACTIVE')");

        assertThat(rows).isEqualTo(1);
    }
}
