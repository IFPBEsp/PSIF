package br.edu.ifpb.psif.difficulties.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.DatabaseTestSupport;
import br.edu.ifpb.psif.TestcontainersConfiguration;

@SpringBootTest(properties = {
        "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
        "psif.auth.bootstrap.enabled=false"
})
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class JdbcActiveStudentCountQueryIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JdbcActiveStudentCountQuery query;

    @Test
    void shouldCountOnlyActiveStudentsForSingleAndBatchLookups() {
        UUID dislexia = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "Dislexia");
        UUID tdah = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "TDAH");
        UUID unused = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "Discalculia");

        UUID active1 = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno1@academico.ifpb.edu.br");
        UUID active2 = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno2@academico.ifpb.edu.br");
        UUID inactive = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno3@academico.ifpb.edu.br");
        jdbcTemplate.update("UPDATE students SET status = 'INACTIVE' WHERE id = ?", inactive);

        jdbcTemplate.update("INSERT INTO student_difficulties (student_id, difficulty_id) VALUES (?, ?)", active1, dislexia);
        jdbcTemplate.update("INSERT INTO student_difficulties (student_id, difficulty_id) VALUES (?, ?)", active2, dislexia);
        jdbcTemplate.update("INSERT INTO student_difficulties (student_id, difficulty_id) VALUES (?, ?)", inactive, dislexia);
        jdbcTemplate.update("INSERT INTO student_difficulties (student_id, difficulty_id) VALUES (?, ?)", inactive, tdah);

        assertThat(query.countActiveStudentsByDifficultyId(dislexia)).isEqualTo(2L);
        assertThat(query.countActiveStudentsByDifficultyId(tdah)).isZero();
        assertThat(query.countActiveStudentsByDifficultyId(unused)).isZero();

        Map<UUID, Long> counts = query.countActiveStudentsByDifficultyIds(List.of(dislexia, tdah, unused));
        assertThat(counts).containsEntry(dislexia, 2L);
        assertThat(counts).doesNotContainKey(tdah);
        assertThat(counts).doesNotContainKey(unused);
        assertThat(query.countActiveStudentsByDifficultyIds(List.of())).isEmpty();
    }
}
