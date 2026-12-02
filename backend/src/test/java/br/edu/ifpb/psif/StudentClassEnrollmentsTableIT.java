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
 * Testes de integracao das restricoes do historico de turmas do aluno.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class StudentClassEnrollmentsTableIT {

    private static final String INSERT_CURRENT =
            "INSERT INTO student_class_enrollments (student_id, school_class_id) VALUES (?, ?)";

    private static final String INSERT_CLOSED =
            "INSERT INTO student_class_enrollments (student_id, school_class_id, ended_at) VALUES (?, ?, now())";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldKeepClosedHistoryAndOneCurrentClass() {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Tecnico em Informatica", 4);
        UUID previousClassId = DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 1, 2026);
        UUID currentClassId = DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 2, 2027);
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");

        jdbcTemplate.update(INSERT_CLOSED, studentId, previousClassId);
        jdbcTemplate.update(INSERT_CURRENT, studentId, currentClassId);

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM student_class_enrollments WHERE student_id = ?", Integer.class, studentId);
        Integer current = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM student_class_enrollments WHERE student_id = ? AND ended_at IS NULL",
                Integer.class, studentId);

        assertThat(total).isEqualTo(2);
        assertThat(current).isEqualTo(1);
    }

    @Test
    void shouldRejectTwoCurrentClassesForSameStudent() {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Tecnico em Informatica", 4);
        UUID firstClassId = DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 1, 2027);
        UUID secondClassId = DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 2, 2027);
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        jdbcTemplate.update(INSERT_CURRENT, studentId, firstClassId);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_CURRENT, studentId, secondClassId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectEndBeforeStart() {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Tecnico em Informatica", 4);
        UUID classId = DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 1, 2027);
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO student_class_enrollments (student_id, school_class_id, started_at, ended_at) "
                        + "VALUES (?, ?, now(), now() - interval '1 day')",
                studentId, classId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownClass() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_CURRENT, studentId, UUID.randomUUID()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
