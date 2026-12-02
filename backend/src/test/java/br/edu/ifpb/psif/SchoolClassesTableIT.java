package br.edu.ifpb.psif;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
 * Testes de integracao das restricoes da tabela de turmas.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class SchoolClassesTableIT {

    private static final String INSERT_CLASS =
            "INSERT INTO school_classes (course_id, grade, school_year) VALUES (?, ?, ?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateActiveClassByDefault() {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Tecnico em Informatica", 4);
        jdbcTemplate.update(INSERT_CLASS, courseId, 2, 2027);

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM school_classes WHERE course_id = ?", String.class, courseId);

        assertThat(status).isEqualTo("ACTIVE");
    }

    @Test
    void shouldRejectDuplicateCourseGradeAndYear() {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Tecnico em Informatica", 4);
        jdbcTemplate.update(INSERT_CLASS, courseId, 2, 2027);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_CLASS, courseId, 2, 2027))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAcceptSameCourseAndGradeInDifferentYears() {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Tecnico em Informatica", 4);
        jdbcTemplate.update(INSERT_CLASS, courseId, 2, 2027);
        jdbcTemplate.update(INSERT_CLASS, courseId, 2, 2028);

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM school_classes WHERE course_id = ?", Integer.class, courseId);

        assertThat(total).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    void shouldRejectGradeOutsideOneToFour(int grade) {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Tecnico em Informatica", 4);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_CLASS, courseId, grade, 2027))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {999, 10000})
    void shouldRejectSchoolYearWithoutFourDigits(int schoolYear) {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Tecnico em Informatica", 4);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_CLASS, courseId, 2, schoolYear))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownCourse() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_CLASS, UUID.randomUUID(), 2, 2027))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
