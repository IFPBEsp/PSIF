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
 * Testes de integracao das restricoes do vinculo entre professor, turma e disciplina.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class TeacherClassAssignmentsTableIT {

    private static final String INSERT_ASSIGNMENT =
            "INSERT INTO teacher_class_assignments (teacher_id, school_class_id, subject) VALUES (?, ?, ?)";

    private static final String INSERT_UNLINKED =
            "INSERT INTO teacher_class_assignments (teacher_id, school_class_id, subject, unlinked_at) "
                    + "VALUES (?, ?, ?, now())";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UUID classId() {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Tecnico em Informatica", 4);
        return DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 2, 2027);
    }

    @Test
    void shouldAcceptSameTeacherWithTwoSubjectsInSameClass() {
        UUID classId = classId();
        UUID teacherId = DatabaseTestSupport.insertTeacher(jdbcTemplate, "prof@ifpb.edu.br");

        jdbcTemplate.update(INSERT_ASSIGNMENT, teacherId, classId, "Matematica");
        jdbcTemplate.update(INSERT_ASSIGNMENT, teacherId, classId, "Fisica");

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM teacher_class_assignments WHERE teacher_id = ?", Integer.class, teacherId);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldAcceptSameSubjectWithOtherTeacherInSameClass() {
        UUID classId = classId();
        UUID firstTeacherId = DatabaseTestSupport.insertTeacher(jdbcTemplate, "prof1@ifpb.edu.br");
        UUID secondTeacherId = DatabaseTestSupport.insertTeacher(jdbcTemplate, "prof2@ifpb.edu.br");

        jdbcTemplate.update(INSERT_ASSIGNMENT, firstTeacherId, classId, "Matematica");
        jdbcTemplate.update(INSERT_ASSIGNMENT, secondTeacherId, classId, "Matematica");

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM teacher_class_assignments WHERE school_class_id = ?", Integer.class, classId);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldRejectSameTeacherAndSubjectTwiceInSameClass() {
        UUID classId = classId();
        UUID teacherId = DatabaseTestSupport.insertTeacher(jdbcTemplate, "prof@ifpb.edu.br");
        jdbcTemplate.update(INSERT_ASSIGNMENT, teacherId, classId, "Matematica");

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_ASSIGNMENT, teacherId, classId, "Matematica"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectSubjectDifferingOnlyByCaseAndAccent() {
        UUID classId = classId();
        UUID teacherId = DatabaseTestSupport.insertTeacher(jdbcTemplate, "prof@ifpb.edu.br");
        jdbcTemplate.update(INSERT_ASSIGNMENT, teacherId, classId, "Matem\u00e1tica");

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_ASSIGNMENT, teacherId, classId, " matematica "))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAcceptSameSubjectAgainAfterUnlinkKeepingHistory() {
        UUID classId = classId();
        UUID teacherId = DatabaseTestSupport.insertTeacher(jdbcTemplate, "prof@ifpb.edu.br");
        jdbcTemplate.update(INSERT_UNLINKED, teacherId, classId, "Matematica");

        jdbcTemplate.update(INSERT_ASSIGNMENT, teacherId, classId, "Matematica");

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM teacher_class_assignments WHERE teacher_id = ?", Integer.class, teacherId);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldRejectBlankSubject() {
        UUID classId = classId();
        UUID teacherId = DatabaseTestSupport.insertTeacher(jdbcTemplate, "prof@ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_ASSIGNMENT, teacherId, classId, "  "))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
