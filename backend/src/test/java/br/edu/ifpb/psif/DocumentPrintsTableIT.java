package br.edu.ifpb.psif;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.students.StudentTestData;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integração das restrições da tabela de impressões.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class DocumentPrintsTableIT {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UUID studentId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        StudentTestData data = new StudentTestData(jdbcTemplate);
        userId = data.psychopedagogue();
        studentId = data.student("aluno@academico.ifpb.edu.br", "Aluno", "ACTIVE", data.minorBirthDate()).profileId();
    }

    @Test
    void shouldKeepEveryPrintOfTheSameDocument() {
        insert("STUDENT_RECORD", studentId, userId);
        insert("STUDENT_RECORD", studentId, userId);

        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM document_prints WHERE student_id = ?", Long.class, studentId)).isEqualTo(2);
    }

    @Test
    void shouldRejectUnknownStudent() {
        assertThatThrownBy(() -> insert("STUDENT_RECORD", UUID.randomUUID(), userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectUnknownUser() {
        assertThatThrownBy(() -> insert("STUDENT_RECORD", studentId, UUID.randomUUID()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectMalformedDocumentType() {
        assertThatThrownBy(() -> insert("ficha do aluno", studentId, userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void insert(String type, UUID student, UUID user) {
        jdbcTemplate.update(
                "INSERT INTO document_prints (document_type, student_id, printed_by) VALUES (?, ?, ?)",
                type, student, user);
    }
}
