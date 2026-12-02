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
 * Testes de integracao das restricoes da tabela de alunos.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class StudentsTableIT {

    private static final String INSERT_STUDENT =
            "INSERT INTO students (user_id, birth_date, city) VALUES (?, DATE '2010-05-20', ?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateActiveStudentWithoutOptionalFieldsByDefault() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "STUDENT", "aluno@academico.ifpb.edu.br");
        jdbcTemplate.update(INSERT_STUDENT, userId, "Esperanca");

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM students WHERE user_id = ?", String.class, userId);
        Integer withoutOptionalFields = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM students WHERE user_id = ? "
                        + "AND phone IS NULL AND address IS NULL AND personal_email IS NULL",
                Integer.class, userId);

        assertThat(status).isEqualTo("ACTIVE");
        assertThat(withoutOptionalFields).isEqualTo(1);
    }

    @Test
    void shouldRejectStudentWithoutCity() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "STUDENT", "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO students (user_id, birth_date) VALUES (?, DATE '2010-05-20')", userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectBlankCity() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "STUDENT", "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_STUDENT, userId, "  "))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectStudentWithoutBirthDate() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "STUDENT", "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO students (user_id, city) VALUES (?, 'Esperanca')", userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectSameUserAsTwoStudents() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "STUDENT", "aluno@academico.ifpb.edu.br");
        jdbcTemplate.update(INSERT_STUDENT, userId, "Esperanca");

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_STUDENT, userId, "Esperanca"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
