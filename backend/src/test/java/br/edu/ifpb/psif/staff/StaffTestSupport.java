package br.edu.ifpb.psif.staff;

import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Inserções diretas no banco para os testes da equipe (T23).
 */
public final class StaffTestSupport {

    private StaffTestSupport() {
    }

    /**
     * Insere uma pessoa da equipe com a situação informada.
     *
     * @param jdbcTemplate acesso ao banco
     * @param name nome da pessoa
     * @param email e-mail da conta
     * @param jobTitle cargo
     * @param status {@code ACTIVE}, {@code AWAITING_FIRST_ACCESS} ou {@code INACTIVE}
     * @return o id da conta
     */
    public static UUID insertStaffMember(
            JdbcTemplate jdbcTemplate, String name, String email, String jobTitle, String status) {
        return insertStaffMember(jdbcTemplate, name, email, jobTitle, status, "hash");
    }

    /**
     * Insere uma pessoa da equipe com a situação e o hash de senha informados.
     *
     * @param jdbcTemplate acesso ao banco
     * @param name nome da pessoa
     * @param email e-mail da conta
     * @param jobTitle cargo
     * @param status {@code ACTIVE}, {@code AWAITING_FIRST_ACCESS} ou {@code INACTIVE}
     * @param passwordHash hash da senha
     * @return o id da conta
     */
    public static UUID insertStaffMember(
            JdbcTemplate jdbcTemplate, String name, String email, String jobTitle, String status,
            String passwordHash) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, job_title, status, first_access_completed_at) "
                        + "VALUES (?, ?, ?, 'PSYCHOPEDAGOGUE', ?, ?, "
                        + "CASE WHEN ? = 'AWAITING_FIRST_ACCESS' THEN NULL ELSE now() END) RETURNING id",
                UUID.class, name, email, passwordHash, jobTitle, status, status);
    }

    /**
     * Insere uma pessoa da equipe Ativa.
     *
     * @param jdbcTemplate acesso ao banco
     * @param name nome da pessoa
     * @param email e-mail da conta
     * @return o id da conta
     */
    public static UUID insertActiveStaffMember(JdbcTemplate jdbcTemplate, String name, String email) {
        return insertStaffMember(jdbcTemplate, name, email, "Psicopedagoga", "ACTIVE");
    }
}
