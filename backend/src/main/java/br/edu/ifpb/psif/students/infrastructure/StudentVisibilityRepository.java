package br.edu.ifpb.psif.students.infrastructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import br.edu.ifpb.psif.students.domain.StudentPage;
import br.edu.ifpb.psif.students.domain.StudentScope;
import br.edu.ifpb.psif.students.domain.StudentSummary;

/**
 * Consulta alunos já restritos ao escopo de visibilidade do perfil.
 * <p>
 * O mesmo predicado é usado na contagem, na listagem paginada e na verificação por aluno, para
 * que o total, a página e a abertura do cadastro nunca divirjam.
 */
@Repository
public class StudentVisibilityRepository {

    private static final String SELECT_SUMMARY = """
            SELECT s.id, u.name, u.email, s.status
            FROM students s
            JOIN users u ON u.id = s.user_id
            """;

    private static final String TEACHER_PREDICATE = """
            s.status = 'ACTIVE'
            AND EXISTS (
                SELECT 1
                FROM teachers t
                JOIN teacher_class_assignments tca
                    ON tca.teacher_id = t.id AND tca.unlinked_at IS NULL
                JOIN student_class_enrollments sce
                    ON sce.school_class_id = tca.school_class_id AND sce.ended_at IS NULL
                WHERE t.user_id = ? AND t.status = 'ACTIVE' AND sce.student_id = s.id
            )
            """;

    private static final String GUARDIAN_PREDICATE = """
            s.status = 'ACTIVE'
            AND EXISTS (
                SELECT 1
                FROM guardians g
                JOIN student_guardians sg
                    ON sg.guardian_id = g.id AND sg.unlinked_at IS NULL
                WHERE g.user_id = ? AND sg.student_id = s.id
            )
            AND (
                s.birth_date > (now() AT TIME ZONE 'America/Sao_Paulo')::date - INTERVAL '18 years'
                OR EXISTS (
                    SELECT 1
                    FROM guardian_access_authorizations a
                    WHERE a.student_id = s.id AND a.revoked_at IS NULL
                )
            )
            """;

    private final JdbcTemplate jdbcTemplate;

    /**
     * Cria a consulta de visibilidade de alunos.
     *
     * @param jdbcTemplate acesso ao banco
     */
    public StudentVisibilityRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Indica se o aluno está no escopo do usuário.
     *
     * @param userId conta do usuário
     * @param scope escopo do perfil
     * @param studentId aluno consultado
     * @return verdadeiro quando o aluno existe e está no escopo
     */
    public boolean canView(UUID userId, StudentScope scope, UUID studentId) {
        Filter filter = filter(scope, userId);
        List<Object> parameters = new ArrayList<>();
        parameters.add(studentId);
        parameters.addAll(filter.parameters());

        String sql = "SELECT EXISTS (SELECT 1 FROM students s WHERE s.id = ? AND " + filter.sql() + ")";
        Boolean result = jdbcTemplate.queryForObject(sql, Boolean.class, parameters.toArray());

        return Boolean.TRUE.equals(result);
    }

    /**
     * Busca um aluno que esteja no escopo do usuário.
     *
     * @param userId conta do usuário
     * @param scope escopo do perfil
     * @param studentId aluno consultado
     * @return o aluno, quando existe e está no escopo
     */
    public Optional<StudentSummary> findVisible(UUID userId, StudentScope scope, UUID studentId) {
        Filter filter = filter(scope, userId);
        List<Object> parameters = new ArrayList<>();
        parameters.add(studentId);
        parameters.addAll(filter.parameters());

        String sql = SELECT_SUMMARY + "WHERE s.id = ? AND " + filter.sql();
        List<StudentSummary> results = jdbcTemplate.query(sql, summaryMapper(), parameters.toArray());

        return results.stream().findFirst();
    }

    /**
     * Lista uma página de alunos no escopo do usuário, contando antes de paginar.
     *
     * @param userId conta do usuário
     * @param scope escopo do perfil
     * @param page número da página, a partir de zero
     * @param size tamanho da página
     * @return a página com o total de alunos no escopo
     */
    public StudentPage findPage(UUID userId, StudentScope scope, int page, int size) {
        Filter filter = filter(scope, userId);

        Long total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM students s WHERE " + filter.sql(),
                Long.class,
                filter.parameters().toArray());

        List<Object> parameters = new ArrayList<>(filter.parameters());
        parameters.add(size);
        parameters.add((long) page * size);

        List<StudentSummary> items = jdbcTemplate.query(
                SELECT_SUMMARY + "WHERE " + filter.sql() + " ORDER BY u.name, s.id LIMIT ? OFFSET ?",
                summaryMapper(),
                parameters.toArray());

        return new StudentPage(items, total == null ? 0 : total);
    }

    private Filter filter(StudentScope scope, UUID userId) {
        return switch (scope) {
            case ALL -> new Filter("TRUE", List.of());
            case TEACHER -> new Filter(TEACHER_PREDICATE, List.of(userId));
            case STUDENT -> new Filter("s.user_id = ? AND s.status = 'ACTIVE'", List.of(userId));
            case GUARDIAN -> new Filter(GUARDIAN_PREDICATE, List.of(userId));
            case NONE -> new Filter("FALSE", List.of());
        };
    }

    private RowMapper<StudentSummary> summaryMapper() {
        return (resultSet, rowNumber) -> new StudentSummary(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("status"));
    }

    private record Filter(String sql, List<Object> parameters) {
    }
}
