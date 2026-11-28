package br.edu.ifpb.psif;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Apoio para criar dados basicos nos testes de integracao do banco.
 */
final class DatabaseTestSupport {

    private DatabaseTestSupport() {
    }

    /**
     * Insere um usuario que nao e da equipe (professor, aluno ou responsavel).
     *
     * @param jdbcTemplate acesso ao banco
     * @param role perfil do usuario
     * @param email e-mail unico do usuario
     * @return o identificador do usuario criado
     */
    static UUID insertUser(JdbcTemplate jdbcTemplate, String role, String email) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role) VALUES ('Usuario Teste', ?, 'hash', ?) RETURNING id",
                UUID.class, email, role);
    }

    /**
     * Insere um curso ativo.
     *
     * @param jdbcTemplate acesso ao banco
     * @param code sigla do curso
     * @param name nome do curso
     * @param seriesCount numero de series do curso
     * @return o identificador do curso criado
     */
    static UUID insertCourse(JdbcTemplate jdbcTemplate, String code, String name, int seriesCount) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO courses (code, name, series_count) VALUES (?, ?, ?) RETURNING id",
                UUID.class, code, name, seriesCount);
    }
}
