package br.edu.ifpb.psif.difficulties.infrastructure;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import br.edu.ifpb.psif.difficulties.domain.ActiveStudentCountQuery;

/**
 * Implementação JDBC da contagem de alunos ativos vinculados às dificuldades.
 */
@Component
public class JdbcActiveStudentCountQuery implements ActiveStudentCountQuery {

    private static final String COUNT_SINGLE_SQL = """
            SELECT COUNT(*)
            FROM student_difficulties sd
            INNER JOIN students s ON s.id = sd.student_id
            WHERE sd.difficulty_id = ?
              AND s.status = 'ACTIVE'
            """;

    private static final String COUNT_MANY_SQL_PREFIX = """
            SELECT sd.difficulty_id, COUNT(*) AS active_count
            FROM student_difficulties sd
            INNER JOIN students s ON s.id = sd.student_id
            WHERE s.status = 'ACTIVE'
              AND sd.difficulty_id IN (""";

    private static final String COUNT_MANY_SQL_SUFFIX = """
            )
            GROUP BY sd.difficulty_id
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcActiveStudentCountQuery(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Map<UUID, Long> countActiveStudentsByDifficultyIds(Collection<UUID> difficultyIds) {
        if (difficultyIds == null || difficultyIds.isEmpty()) {
            return Map.of();
        }

        String placeholders = String.join(", ", Collections.nCopies(difficultyIds.size(), "?"));
        String sql = COUNT_MANY_SQL_PREFIX + placeholders + COUNT_MANY_SQL_SUFFIX;

        Map<UUID, Long> counts = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            counts.put(rs.getObject("difficulty_id", UUID.class), rs.getLong("active_count"));
        }, difficultyIds.toArray());

        return counts;
    }

    @Override
    public long countActiveStudentsByDifficultyId(UUID difficultyId) {
        Long count = jdbcTemplate.queryForObject(COUNT_SINGLE_SQL, Long.class, difficultyId);
        return count == null ? 0L : count;
    }
}
