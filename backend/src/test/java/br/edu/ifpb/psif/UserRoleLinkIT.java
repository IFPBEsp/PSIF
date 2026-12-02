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

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integracao que garantem que professor, aluno e responsavel usam usuarios do perfil correto.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class UserRoleLinkIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldRejectTeacherLinkedToStudentUser() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "STUDENT", "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update("INSERT INTO teachers (user_id) VALUES (?)", userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectStudentLinkedToTeacherUser() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "TEACHER", "prof@ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO students (user_id, birth_date, city) VALUES (?, DATE '2010-05-20', 'Esperanca')",
                userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectGuardianAccountLinkedToStudentUser() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "STUDENT", "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO guardians (user_id, name, relationship, phone) "
                        + "VALUES (?, 'Maria Souza', 'MOTHER', '(83) 99999-0000')",
                userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectOverridingTheRoleColumnOfATeacher() {
        UUID userId = DatabaseTestSupport.insertUser(jdbcTemplate, "STUDENT", "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO teachers (user_id, user_role) VALUES (?, 'STUDENT')", userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectChangingTheRoleOfAUserAlreadyLinkedToATeacher() {
        DatabaseTestSupport.insertTeacher(jdbcTemplate, "prof@ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "UPDATE users SET role = 'STUDENT' WHERE email = 'prof@ifpb.edu.br'"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
