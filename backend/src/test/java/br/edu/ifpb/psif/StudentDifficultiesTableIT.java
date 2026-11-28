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
 * Testes de integracao das restricoes do vinculo entre aluno e dificuldade.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class StudentDifficultiesTableIT {

    private static final String INSERT_LINK =
            "INSERT INTO student_difficulties (student_id, difficulty_id) VALUES (?, ?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldLinkSeveralDifficultiesToOneStudent() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        UUID firstDifficultyId = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "Dislexia");
        UUID secondDifficultyId = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "TDAH");

        jdbcTemplate.update(INSERT_LINK, studentId, firstDifficultyId);
        jdbcTemplate.update(INSERT_LINK, studentId, secondDifficultyId);

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM student_difficulties WHERE student_id = ?", Integer.class, studentId);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldLinkSameDifficultyToSeveralStudents() {
        UUID difficultyId = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "Dislexia");
        UUID firstStudentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno1@academico.ifpb.edu.br");
        UUID secondStudentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno2@academico.ifpb.edu.br");

        jdbcTemplate.update(INSERT_LINK, firstStudentId, difficultyId);
        jdbcTemplate.update(INSERT_LINK, secondStudentId, difficultyId);

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM student_difficulties WHERE difficulty_id = ?", Integer.class, difficultyId);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldRejectSameDifficultyTwiceForSameStudent() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        UUID difficultyId = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "Dislexia");
        jdbcTemplate.update(INSERT_LINK, studentId, difficultyId);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_LINK, studentId, difficultyId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownDifficulty() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_LINK, studentId, UUID.randomUUID()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
