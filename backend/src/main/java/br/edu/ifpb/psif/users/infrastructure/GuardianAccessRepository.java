package br.edu.ifpb.psif.users.infrastructure;

import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Consulta o vínculo do responsável com alunos que ainda permitem acesso.
 */
@Repository
public class GuardianAccessRepository {

    private static final String HAS_ACCESS_SQL = """
            SELECT EXISTS (
                SELECT 1
                FROM guardians g
                JOIN student_guardians sg ON sg.guardian_id = g.id AND sg.unlinked_at IS NULL
                JOIN students s ON s.id = sg.student_id AND s.status = 'ACTIVE'
                WHERE g.user_id = ?
                  AND (
                      s.birth_date > (now() AT TIME ZONE 'America/Sao_Paulo')::date - INTERVAL '18 years'
                      OR EXISTS (
                          SELECT 1
                          FROM guardian_access_authorizations a
                          WHERE a.student_id = s.id AND a.revoked_at IS NULL
                      )
                  )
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
