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
 * Testes de integracao das restricoes da tabela de professores.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class TeachersTableIT {

    private static final String INSERT_TEACHER = "INSERT INTO teachers (user_id) VALUES (?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateActiveTeacherWithoutPhoneByDefault() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "TEACHER", "prof@ifpb.edu.br");
        jdbcTemplate.update(INSERT_TEACHER, userId);

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM teachers WHERE user_id = ?", String.class, userId);
        String phone = jdbcTemplate.queryForObject(
                "SELECT phone FROM teachers WHERE user_id = ?", String.class, userId);

        assertThat(status).isEqualTo("ACTIVE");
        assertThat(phone).isNull();
    }

    @Test
    void shouldRejectSameUserAsTwoTeachers() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "TEACHER", "prof@ifpb.edu.br");
        jdbcTemplate.update(INSERT_TEACHER, userId);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_TEACHER, userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectTeacherWithoutUser() {
        assertThatThrownBy(() -> jdbcTemplate.update("INSERT INTO teachers (user_id) VALUES (NULL)"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownStatus() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "TEACHER", "prof@ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO teachers (user_id, status) VALUES (?, 'ARCHIVED')", userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
