package br.edu.ifpb.psif;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integracao das restricoes do vinculo entre aluno e responsavel.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class StudentGuardiansTableIT {

    private static final String INSERT_LINK =
            "INSERT INTO student_guardians (student_id, guardian_id) VALUES (?, ?)";

    private static final String INSERT_UNLINKED =
            "INSERT INTO student_guardians (student_id, guardian_id, unlinked_at) VALUES (?, ?, now())";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldLinkSameGuardianToTwoStudents() {
        UUID guardianId = DatabaseTestSupport.insertGuardian(jdbcTemplate, "Maria Souza");
        UUID firstStudentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "irmao1@academico.ifpb.edu.br");
        UUID secondStudentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "irmao2@academico.ifpb.edu.br");

        jdbcTemplate.update(INSERT_LINK, firstStudentId, guardianId);
        jdbcTemplate.update(INSERT_LINK, secondStudentId, guardianId);

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM student_guardians WHERE guardian_id = ?", Integer.class, guardianId);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldRejectSameCurrentLinkTwice() {
        UUID guardianId = DatabaseTestSupport.insertGuardian(jdbcTemplate, "Maria Souza");
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        jdbcTemplate.update(INSERT_LINK, studentId, guardianId);

        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_LINK, studentId, guardianId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldLinkAgainAfterUnlinkKeepingHistory() {
        UUID guardianId = DatabaseTestSupport.insertGuardian(jdbcTemplate, "Maria Souza");
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        jdbcTemplate.update(INSERT_UNLINKED, studentId, guardianId);

        jdbcTemplate.update(INSERT_LINK, studentId, guardianId);

        Integer total = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM student_guardians WHERE student_id = ?", Integer.class, studentId);

        assertThat(total).isEqualTo(2);
    }

    @Test
    void shouldRejectUnlinkBeforeLink() {
        UUID guardianId = DatabaseTestSupport.insertGuardian(jdbcTemplate, "Maria Souza");
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO student_guardians (student_id, guardian_id, linked_at, unlinked_at) "
                        + "VALUES (?, ?, now(), now() - interval '1 day')",
                studentId, guardianId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldListGuardiansInRegistrationOrderWhenLinkedInTheSameStatement() {
        UUID studentId = DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");
        UUID first = DatabaseTestSupport.insertGuardian(jdbcTemplate, "Primeiro Responsavel");
        UUID second = DatabaseTestSupport.insertGuardian(jdbcTemplate, "Segundo Responsavel");

        jdbcTemplate.update(
                "INSERT INTO student_guardians (student_id, guardian_id) VALUES (?, ?), (?, ?)",
                studentId, first, studentId, second);

        List<String> names = jdbcTemplate.queryForList(
                "SELECT g.name FROM student_guardians sg JOIN guardians g ON g.id = sg.guardian_id "
                        + "WHERE sg.student_id = ? ORDER BY sg.registration_order",
                String.class, studentId);

        assertThat(names).containsExactly("Primeiro Responsavel", "Segundo Responsavel");
    }
}
