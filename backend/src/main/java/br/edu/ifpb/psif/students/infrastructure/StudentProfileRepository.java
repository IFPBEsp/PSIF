package br.edu.ifpb.psif.students.infrastructure;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import br.edu.ifpb.psif.students.domain.ClassPeriod;
import br.edu.ifpb.psif.students.domain.GuardianPeriod;
import br.edu.ifpb.psif.students.domain.StudentClass;
import br.edu.ifpb.psif.students.domain.StudentDifficulty;
import br.edu.ifpb.psif.students.domain.StudentGuardian;
import br.edu.ifpb.psif.students.domain.StudentRecord;

/**
 * Lê os dados do perfil de um aluno. Não aplica visibilidade: quem chama confere antes.
 */
@Repository
public class StudentProfileRepository {

    private static final String SELECT_RECORD = """
            SELECT s.id, u.name, u.email, s.birth_date, s.phone, s.address, s.city, s.personal_email, s.status
            FROM students s
            JOIN users u ON u.id = s.user_id
            WHERE s.id = ?
            """;

    private static final String SELECT_CLASSES = """
            SELECT c.code, c.name, sc.grade, sc.school_year, sce.started_at, sce.ended_at
            FROM student_class_enrollments sce
            JOIN school_classes sc ON sc.id = sce.school_class_id
            JOIN courses c ON c.id = sc.course_id
            WHERE sce.student_id = ?
            """;

    private static final String SELECT_DIFFICULTIES = """
            SELECT d.id, d.name, d.description
            FROM student_difficulties sd
            JOIN difficulties d ON d.id = sd.difficulty_id
            WHERE sd.student_id = ?
            ORDER BY lower(immutable_unaccent(d.name))
            """;

    private static final String SELECT_GUARDIANS = """
            SELECT g.id, g.name, g.relationship, g.phone, u.email, sg.linked_at, sg.unlinked_at
            FROM student_guardians sg
            JOIN guardians g ON g.id = sg.guardian_id
            LEFT JOIN users u ON u.id = g.user_id
            WHERE sg.student_id = ?
            """;

    private final JdbcTemplate jdbcTemplate;

    /**
     * Cria a leitura do perfil do aluno.
     *
     * @param jdbcTemplate acesso ao banco
     */
    public StudentProfileRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Localiza o cadastro de aluno de uma conta.
     *
     * @param userId conta do aluno
     * @return o identificador do aluno, quando a conta tem cadastro
     */
    public Optional<UUID> findStudentIdByUser(UUID userId) {
        return jdbcTemplate.queryForList("SELECT id FROM students WHERE user_id = ?", UUID.class, userId).stream()
                .findFirst();
    }

    /**
     * Lê os dados pessoais de um aluno que existe.
     *
     * @param studentId aluno
     * @return os dados pessoais
     */
    public StudentRecord findRecord(UUID studentId) {
        return jdbcTemplate.queryForObject(
                SELECT_RECORD,
                (resultSet, rowNumber) -> new StudentRecord(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getObject("birth_date", LocalDate.class),
                        resultSet.getString("phone"),
                        resultSet.getString("address"),
                        resultSet.getString("city"),
                        resultSet.getString("personal_email"),
                        resultSet.getString("status")),
                studentId);
    }

    /**
     * Lê a turma da matrícula aberta.
     *
     * @param studentId aluno
     * @return a turma atual, quando existe
     */
    public Optional<StudentClass> findCurrentClass(UUID studentId) {
        return jdbcTemplate.query(
                SELECT_CLASSES + "AND sce.ended_at IS NULL",
                (resultSet, rowNumber) -> toClass(resultSet),
                studentId).stream().findFirst();
    }

    /**
     * Lista as turmas anteriores, da mais recente para a mais antiga.
     *
     * @param studentId aluno
     * @return os períodos encerrados
     */
    public List<ClassPeriod> findClassHistory(UUID studentId) {
        return jdbcTemplate.query(
                SELECT_CLASSES + "AND sce.ended_at IS NOT NULL ORDER BY sce.ended_at DESC, sce.started_at DESC",
                (resultSet, rowNumber) -> new ClassPeriod(
                        toClass(resultSet), toInstant(resultSet, "started_at"), toInstant(resultSet, "ended_at")),
                studentId);
    }

    /**
     * Lista as dificuldades do aluno em ordem de nome, inclusive as inativas no catálogo.
     *
     * @param studentId aluno
     * @return as dificuldades
     */
    public List<StudentDifficulty> findDifficulties(UUID studentId) {
        return jdbcTemplate.query(
                SELECT_DIFFICULTIES,
                (resultSet, rowNumber) -> new StudentDifficulty(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("name"),
                        resultSet.getString("description")),
                studentId);
    }

    /**
     * Lista os responsáveis vinculados, em ordem de cadastro.
     *
     * @param studentId aluno
     * @return os responsáveis
     */
    public List<StudentGuardian> findGuardians(UUID studentId) {
        return jdbcTemplate.query(
                SELECT_GUARDIANS + "AND sg.unlinked_at IS NULL ORDER BY sg.registration_order",
                (resultSet, rowNumber) -> toGuardian(resultSet),
                studentId);
    }

    /**
     * Lista os vínculos encerrados com responsáveis, do mais recente para o mais antigo.
     *
     * @param studentId aluno
     * @return os vínculos encerrados
     */
    public List<GuardianPeriod> findGuardianHistory(UUID studentId) {
        return jdbcTemplate.query(
                SELECT_GUARDIANS + "AND sg.unlinked_at IS NOT NULL ORDER BY sg.unlinked_at DESC, sg.linked_at DESC",
                (resultSet, rowNumber) -> new GuardianPeriod(
                        toGuardian(resultSet), toInstant(resultSet, "linked_at"), toInstant(resultSet, "unlinked_at")),
                studentId);
    }

    private StudentClass toClass(ResultSet resultSet) throws SQLException {
        return new StudentClass(
                resultSet.getString("code"),
                resultSet.getString("name"),
                resultSet.getInt("grade"),
                resultSet.getInt("school_year"));
    }

    private StudentGuardian toGuardian(ResultSet resultSet) throws SQLException {
        return new StudentGuardian(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getString("relationship"),
                resultSet.getString("phone"),
                resultSet.getString("email"));
    }

    private Instant toInstant(ResultSet resultSet, String column) throws SQLException {
        return resultSet.getObject(column, OffsetDateTime.class).toInstant();
    }
}
