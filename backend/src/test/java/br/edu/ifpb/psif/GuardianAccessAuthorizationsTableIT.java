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
 * Testes de integracao das restricoes da autorizacao de acesso dos responsaveis.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class GuardianAccessAuthorizationsTableIT {

    private static final String INSERT_CURRENT =
            "INSERT INTO guardian_access_authorizations (student_id, authorized_by) VALUES (?, ?)";

    private static final String INSERT_REVOKED =
            "INSERT INTO guardian_access_authorizations (student_id, authorized_by, revoked_at, revoked_by) "
                    + "VALUES (?, ?, now(), ?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldRecordWhoAuthorizedAndLeaveItUnrevoked() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        UUID authorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "ana@ifpb.edu.br");

        jdbcTemplate.update(INSERT_CURRENT, studentId, authorId);

        Integer current = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM guardian_access_authorizations "
                        + "WHERE student_id = ? AND authorized_by = ? AND revoked_at IS NULL",
                Integer.class, studentId, authorId);

        assertThat(current).isEqualTo(1);
    }

    @Test
    void shouldRejectSecondCurrentAuthorizationForSameStudent() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        UUID authorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "ana@ifpb.edu.br");
        jdbcTemplate.update(INSERT_CURRENT, studentId, authorId);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_CURRENT, studentId, authorId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAcceptNewAuthorizationAfterRevocation() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        UUID authorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "ana@ifpb.edu.br");
        jdbcTemplate.update(INSERT_REVOKED, studentId, authorId, authorId);

        jdbcTemplate.update(INSERT_CURRENT, studentId, authorId);

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM guardian_access_authorizations WHERE student_id = ?",
                Integer.class, studentId);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldRejectRevocationWithoutWhoRevoked() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        UUID authorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "ana@ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO guardian_access_authorizations (student_id, authorized_by, revoked_at) "
                        + "VALUES (?, ?, now())",
                studentId, authorId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectAuthorizationWithoutAuthor() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO guardian_access_authorizations (student_id) VALUES (?)", studentId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
