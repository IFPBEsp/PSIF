package br.edu.ifpb.psif.users.infrastructure;

import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Consulta o vínculo do responsável com alunos que ainda permitem acesso.
 * <p>
 * A regra de vínculo, aluno ativo, maioridade e autorização vive na view
 * {@code guardian_student_access}, compartilhada com a visibilidade de alunos.
 */
@Repository
public class GuardianAccessRepository {

    private static final String HAS_ACCESS_SQL = """
            SELECT EXISTS (
                SELECT 1
                FROM guardian_student_access access
                WHERE access.guardian_user_id = ?
            )
            """;

    private final JdbcTemplate jdbcTemplate;

    /**
     * Cria a consulta de acesso do responsável.
     *
     * @param jdbcTemplate acesso ao banco
     */
    public GuardianAccessRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Indica se o responsável ainda tem acesso a ao menos um aluno ativo menor de 18 anos ou com
     * autorização vigente.
     *
     * @param userId conta do responsável
     * @return verdadeiro quando o acesso é permitido
     */
    public boolean hasAccess(UUID userId) {
        Boolean result = jdbcTemplate.queryForObject(HAS_ACCESS_SQL, Boolean.class, userId);
        return Boolean.TRUE.equals(result);
    }
}
