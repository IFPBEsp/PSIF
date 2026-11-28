package br.edu.ifpb.psif;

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
 * Testes de integracao das restricoes da tabela de cursos.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class CoursesTableIT {

    private static final String INSERT_COURSE =
            "INSERT INTO courses (code, name, series_count) VALUES (?, ?, ?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateActiveCourseByDefault() {
        jdbcTemplate.update(INSERT_COURSE, "TIN", "Tecnico em Informatica", 4);

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM courses WHERE code = 'TIN'", String.class);

        assertThat(status).isEqualTo("ACTIVE");
    }

    @Test
    void shouldRejectDuplicateCodeIgnoringCase() {
        jdbcTemplate.update(INSERT_COURSE, "TIN", "Tecnico em Informatica", 4);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_COURSE, "tin", "Outro Curso", 3))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectDuplicateNameIgnoringCaseAndAccent() {
        jdbcTemplate.update(INSERT_COURSE, "TIN", "Inform\u00e1tica", 4);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_COURSE, "INF", "INFORMATICA", 3))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    void shouldRejectSeriesCountOutsideOneToFour(int seriesCount) {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_COURSE, "TIN", "Tecnico em Informatica", seriesCount))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAcceptSeriesCountLimits() {
        jdbcTemplate.update(INSERT_COURSE, "UM", "Curso de uma serie", 1);
        jdbcTemplate.update(INSERT_COURSE, "QUATRO", "Curso de quatro series", 4);

        Integer total = jdbcTemplate.queryForObject("SELECT count(*) FROM courses", Integer.class);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldRejectCodeLongerThanTenCharacters() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_COURSE, "ABCDEFGHIJK", "Tecnico em Informatica", 4))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectBlankCode() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_COURSE, "  ", "Tecnico em Informatica", 4))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
