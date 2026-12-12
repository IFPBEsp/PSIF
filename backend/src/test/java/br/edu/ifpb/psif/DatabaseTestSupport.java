package br.edu.ifpb.psif;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Apoio para criar dados basicos nos testes de integracao do banco.
 */
public final class DatabaseTestSupport {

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
    public static UUID insertUser(JdbcTemplate jdbcTemplate, String role, String email) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role) VALUES ('Usuario Teste', ?, 'hash', ?) RETURNING id",
                UUID.class, email, role);
    }

    /**
     * Insere um usuario da equipe psicopedagogica.
     *
     * @param jdbcTemplate acesso ao banco
     * @param email e-mail unico do usuario
     * @return o identificador do usuario criado
     */
    public static UUID insertPsychopedagogue(JdbcTemplate jdbcTemplate, String email) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, job_title) "
                        + "VALUES ('Psicopedagoga Teste', ?, 'hash', 'PSYCHOPEDAGOGUE', 'Psicopedagoga') RETURNING id",
                UUID.class, email);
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
    public static UUID insertCourse(JdbcTemplate jdbcTemplate, String code, String name, int seriesCount) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO courses (code, name, series_count) VALUES (?, ?, ?) RETURNING id",
                UUID.class, code, name, seriesCount);
    }

    /**
     * Insere uma turma ativa de um curso.
     *
     * @param jdbcTemplate acesso ao banco
     * @param courseId curso da turma
     * @param grade serie da turma
     * @param schoolYear ano letivo da turma
     * @return o identificador da turma criada
     */
    public static UUID insertClass(JdbcTemplate jdbcTemplate, UUID courseId, int grade, int schoolYear) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO school_classes (course_id, grade, school_year) VALUES (?, ?, ?) RETURNING id",
                UUID.class, courseId, grade, schoolYear);
    }

    /**
     * Insere um aluno ativo com o respectivo usuario.
     *
     * @param jdbcTemplate acesso ao banco
     * @param email e-mail unico do usuario do aluno
     * @return o identificador do aluno criado
     */
    public static UUID insertStudent(JdbcTemplate jdbcTemplate, String email) {
        UUID userId = insertUser(jdbcTemplate, "STUDENT", email);
        return jdbcTemplate.queryForObject(
                "INSERT INTO students (user_id, birth_date, city) VALUES (?, DATE '2010-05-20', 'Esperanca') RETURNING id",
                UUID.class, userId);
    }

    /**
     * Insere um professor ativo com o respectivo usuario.
     *
     * @param jdbcTemplate acesso ao banco
     * @param email e-mail unico do usuario do professor
     * @return o identificador do professor criado
     */
    public static UUID insertTeacher(JdbcTemplate jdbcTemplate, String email) {
        UUID userId = insertUser(jdbcTemplate, "TEACHER", email);
        return jdbcTemplate.queryForObject(
                "INSERT INTO teachers (user_id) VALUES (?) RETURNING id", UUID.class, userId);
    }

    /**
     * Insere um responsavel que e so um contato, sem conta.
     *
     * @param jdbcTemplate acesso ao banco
     * @param name nome do responsavel
     * @return o identificador do responsavel criado
     */
    public static UUID insertGuardian(JdbcTemplate jdbcTemplate, String name) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO guardians (name, relationship, phone) VALUES (?, 'MOTHER', '(83) 99999-0000') RETURNING id",
                UUID.class, name);
    }

    /**
     * Insere uma dificuldade ativa.
     *
     * @param jdbcTemplate acesso ao banco
     * @param name nome unico da dificuldade
     * @return o identificador da dificuldade criada
     */
    public static UUID insertDifficulty(JdbcTemplate jdbcTemplate, String name) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO difficulties (name, type, description) VALUES (?, 'DISORDER', 'Descricao') RETURNING id",
                UUID.class, name);
    }
}
