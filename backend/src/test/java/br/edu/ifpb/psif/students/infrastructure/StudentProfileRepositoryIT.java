package br.edu.ifpb.psif.students.infrastructure;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.students.StudentTestData;
import br.edu.ifpb.psif.students.StudentTestData.Account;
import br.edu.ifpb.psif.students.domain.StudentClass;
import br.edu.ifpb.psif.students.domain.StudentDifficulty;
import br.edu.ifpb.psif.students.domain.StudentGuardian;
import br.edu.ifpb.psif.students.domain.StudentRecord;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integração da leitura dos dados do perfil do aluno.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class StudentProfileRepositoryIT {

    @Autowired
    private StudentProfileRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private StudentTestData data;
    private Account student;

    @BeforeEach
    void setUp() {
        data = new StudentTestData(jdbcTemplate);
        student = data.student("joao@academico.ifpb.edu.br", "João Pedro Silva", "ACTIVE", data.minorBirthDate());
    }

    @Test
    void shouldReadPersonalData() {
        assertThat(repository.findRecord(student.profileId())).isEqualTo(new StudentRecord(
                student.profileId(), "João Pedro Silva", "joao@academico.ifpb.edu.br", data.minorBirthDate(),
                "(83) 98888-0001", "Rua das Flores, 100", "Esperança", "pessoal@email.com", "ACTIVE"));
    }

    @Test
    void shouldFindStudentByUser() {
        assertThat(repository.findStudentIdByUser(student.userId())).contains(student.profileId());
        assertThat(repository.findStudentIdByUser(UUID.randomUUID())).isEmpty();
    }

    @Test
    void shouldSeparateCurrentClassFromFinishedOnes() {
        UUID course = data.course("TIN");
        data.enrollInThePast(student.profileId(), data.schoolClass(course, 1, 2024), 700, 400);
        data.enrollInThePast(student.profileId(), data.schoolClass(course, 2, 2025), 400, 30);
        data.enroll(student.profileId(), data.schoolClass(course, 3, 2026));

        assertThat(repository.findCurrentClass(student.profileId()))
                .contains(new StudentClass("TIN", "Curso TIN", 3, 2026));
        assertThat(repository.findClassHistory(student.profileId()))
                .extracting(period -> period.schoolClass().grade())
                .containsExactly(2, 1);
        assertThat(repository.findClassHistory(student.profileId()))
                .allSatisfy(period -> assertThat(period.endedAt()).isAfter(period.startedAt()));
    }

    @Test
    void shouldReturnNoClassWithoutOpenEnrollment() {
        assertThat(repository.findCurrentClass(student.profileId())).isEmpty();
        assertThat(repository.findClassHistory(student.profileId())).isEmpty();
    }

    @Test
    void shouldSortDifficultiesIgnoringAccentsAndKeepInactiveOnes() {
        data.difficulty(student.profileId(), "TDAH", "ACTIVE");
        data.difficulty(student.profileId(), "Dislexia", "INACTIVE");
        data.difficulty(student.profileId(), "Ágrafia", "ACTIVE");

        assertThat(repository.findDifficulties(student.profileId()))
                .extracting(StudentDifficulty::name)
                .containsExactly("Ágrafia", "Dislexia", "TDAH");
        assertThat(repository.findDifficulties(student.profileId()).get(0).description())
                .isEqualTo("Descrição de Ágrafia");
    }

    @Test
    void shouldListLinkedGuardiansInRegistrationOrder() {
        Account maria = data.guardian("maria@email.com", "Maria Silva");
        UUID jose = data.guardianWithoutAccount("José Silva");
        data.link(student.profileId(), maria.profileId());
        data.link(student.profileId(), jose);

        assertThat(repository.findGuardians(student.profileId())).containsExactly(
                new StudentGuardian(
                        maria.profileId(), "Maria Silva", "MOTHER", "(83) 99111-0001", "maria@email.com"),
                new StudentGuardian(jose, "José Silva", "MOTHER", "(83) 99111-0001", null));
        assertThat(repository.findGuardianHistory(student.profileId())).isEmpty();
    }

    @Test
    void shouldKeepPastLinkOfGuardianLinkedAgain() {
        UUID jose = data.guardianWithoutAccount("José Silva");
        UUID rosa = data.guardianWithoutAccount("Rosa Silva");
        data.linkInThePast(student.profileId(), rosa, 300, 200);
        data.linkInThePast(student.profileId(), jose, 100, 50);
        data.link(student.profileId(), jose);

        assertThat(repository.findGuardians(student.profileId()))
                .extracting(StudentGuardian::name)
                .containsExactly("José Silva");
        assertThat(repository.findGuardianHistory(student.profileId()))
                .extracting(period -> period.guardian().name())
                .containsExactly("José Silva", "Rosa Silva");
    }
}
