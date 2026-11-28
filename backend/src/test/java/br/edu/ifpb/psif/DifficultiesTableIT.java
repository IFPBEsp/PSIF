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
 * Testes de integracao das restricoes da tabela de dificuldades.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class DifficultiesTableIT {

    private static final String INSERT_DIFFICULTY =
            "INSERT INTO difficulties (name, type, description) VALUES (?, ?, ?)";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateActiveDifficultyWithoutOptionalFields() {
        jdbcTemplate.update(INSERT_DIFFICULTY, "Dislexia", "LEARNING_DIFFICULTY", "Dificuldade de leitura");

        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM difficulties WHERE name = 'Dislexia'", String.class);

        assertThat(status).isEqualTo("ACTIVE");
    }

    @Test
    void shouldRejectNameDifferingOnlyByAccentAndCase() {
        jdbcTemplate.update(INSERT_DIFFICULTY, "Dislexia", "LEARNING_DIFFICULTY", "Dificuldade de leitura");

        assertThatThrownBy(() -> jdbcTemplate.update(
                INSERT_DIFFICULTY, "disl\u00e9xia", "LEARNING_DIFFICULTY", "Outra descricao"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAcceptDescriptionWithExactlyThreeHundredCharacters() {
        int rows = jdbcTemplate.update(INSERT_DIFFICULTY, "Dislexia", "LEARNING_DIFFICULTY", "x".repeat(300));

        assertThat(rows).isEqualTo(1);
    }

    @Test
    void shouldRejectDescriptionLongerThanThreeHundredCharacters() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                INSERT_DIFFICULTY, "Dislexia", "LEARNING_DIFFICULTY", "x".repeat(301)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectBlankDescription() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_DIFFICULTY, "Dislexia", "LEARNING_DIFFICULTY", "  "))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownType() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_DIFFICULTY, "Dislexia", "SYNDROME", "Descricao"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
