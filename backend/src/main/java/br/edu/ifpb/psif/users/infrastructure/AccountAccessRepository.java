package br.edu.ifpb.psif.users.infrastructure;

import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserStatus;

/**
 * Decide se uma conta ainda pode acessar o sistema.
 * <p>
 * O status de Professor e Aluno fica em {@code teachers} e {@code students}, porque
 * {@code ck_users_status_role} impede {@code users.status = 'INACTIVE'} nesses perfis. O
 * responsável depende de ao menos um aluno vinculado com acesso permitido.
 */
@Repository
public class AccountAccessRepository {

    private static final String ACTIVE_TEACHER_SQL = """
            SELECT EXISTS (
                SELECT 1
                FROM teachers t
                WHERE t.user_id = ? AND t.status = 'ACTIVE'
            )
            """;

    private static final String ACTIVE_STUDENT_SQL = """
            SELECT EXISTS (
                SELECT 1
                FROM students s
                WHERE s.user_id = ? AND s.status = 'ACTIVE'
            )
            """;

    private final JdbcTemplate jdbcTemplate;
    private final GuardianAccessRepository guardianAccess;

    /**
     * Cria a consulta de acesso das contas.
     *
     * @param jdbcTemplate acesso ao banco
     * @param guardianAccess consulta de acesso do responsável
     */
    public AccountAccessRepository(JdbcTemplate jdbcTemplate, GuardianAccessRepository guardianAccess) {
        this.jdbcTemplate = jdbcTemplate;
        this.guardianAccess = guardianAccess;
    }

    /**
     * Indica se a conta ainda pode acessar o sistema, considerando o status do perfil.
     *
     * @param user conta consultada
     * @return verdadeiro quando a conta e o perfil permitem acesso
     */
    public boolean hasAccess(User user) {
        if (user.getStatus() == UserStatus.INACTIVE) {
            return false;
        }

        return switch (user.getRole()) {
            case PSYCHOPEDAGOGUE -> true;
            case TEACHER -> exists(ACTIVE_TEACHER_SQL, user.getId());
            case STUDENT -> exists(ACTIVE_STUDENT_SQL, user.getId());
            case GUARDIAN -> guardianAccess.hasAccess(user.getId());
        };
    }

    private boolean exists(String sql, UUID userId) {
        Boolean result = jdbcTemplate.queryForObject(sql, Boolean.class, userId);
        return Boolean.TRUE.equals(result);
    }
}
