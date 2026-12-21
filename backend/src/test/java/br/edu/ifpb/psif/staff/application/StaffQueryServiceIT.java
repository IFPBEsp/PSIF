package br.edu.ifpb.psif.staff.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.DatabaseTestSupport;
import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.shared.error.FieldValidationException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.users.domain.User;

import static br.edu.ifpb.psif.staff.StaffTestSupport.insertActiveStaffMember;
import static br.edu.ifpb.psif.staff.StaffTestSupport.insertStaffMember;

/**
 * Testes de integração da leitura da equipe com PostgreSQL real.
 */
@SpringBootTest(properties = "psif.auth.bootstrap.enabled=false")
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
@Transactional
class StaffQueryServiceIT {

    @Autowired
    private StaffQueryService queryService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldPageTwentyFivePeopleIntoTwentyAndFiveOrderedByName() {
        for (int i = 25; i >= 1; i--) {
            insertActiveStaffMember(jdbcTemplate, String.format("Pessoa %02d", i), "pessoa" + i + "@ifpb.edu.br");
        }

        Page<User> first = queryService.list(null, null, 0, 20, null);
        Page<User> second = queryService.list(null, null, 1, 20, null);

        assertThat(first.getContent()).hasSize(20);
        assertThat(second.getContent()).hasSize(5);
        assertThat(first.getTotalElements()).isEqualTo(25);
        assertThat(first.getContent().get(0).getName()).isEqualTo("Pessoa 01");
        assertThat(second.getContent().get(4).getName()).isEqualTo("Pessoa 25");
    }

    @Test
    void shouldOrderByNameIgnoringAccentAndCase() {
        insertActiveStaffMember(jdbcTemplate, "Zélia", "zelia@ifpb.edu.br");
        insertActiveStaffMember(jdbcTemplate, "Érica", "erica@ifpb.edu.br");
        insertActiveStaffMember(jdbcTemplate, "ana", "ana@ifpb.edu.br");
        insertActiveStaffMember(jdbcTemplate, "Bruno", "bruno@ifpb.edu.br");

        assertThat(queryService.list(null, null, 0, 20, null).getContent())
                .extracting(User::getName).containsExactly("ana", "Bruno", "Érica", "Zélia");
        assertThat(queryService.list(null, null, 0, 20, "name,asc").getTotalElements()).isEqualTo(4);
    }

    @Test
    void shouldListOnlyPsychopedagoguesIncludingTheFirstAccountWithoutAuthor() {
        UUID firstAccount = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        DatabaseTestSupport.insertTeacher(jdbcTemplate, "professor@ifpb.edu.br");
        DatabaseTestSupport.insertStudent(jdbcTemplate, "aluno@academico.ifpb.edu.br");

        Page<User> all = queryService.list(null, "TODOS", 0, 20, null);

        assertThat(all.getContent()).extracting(User::getId).containsExactly(firstAccount);
        assertThat(all.getContent().get(0).getCreatedBy()).isNull();
        assertThat(all.getContent().get(0).getCreatedAt()).isNotNull();
    }

    @Test
    void shouldDefaultToActiveAndAwaitingAndFilterInactiveAndAll() {
        insertStaffMember(jdbcTemplate, "Ativa", "ativa@ifpb.edu.br", "Psicopedagoga", "ACTIVE");
        insertStaffMember(jdbcTemplate, "Nova", "nova@ifpb.edu.br", "Psicopedagoga", "AWAITING_FIRST_ACCESS");
        insertStaffMember(jdbcTemplate, "Saiu", "saiu@ifpb.edu.br", "Psicopedagoga", "INACTIVE");

        assertThat(queryService.list(null, null, 0, 20, null).getContent())
                .extracting(User::getName).containsExactly("Ativa", "Nova");
        assertThat(queryService.list(null, "INATIVOS", 0, 20, null).getContent())
                .extracting(User::getName).containsExactly("Saiu");
        assertThat(queryService.list(null, "TODOS", 0, 20, null).getContent())
                .extracting(User::getName).containsExactly("Ativa", "Nova", "Saiu");
    }

    @Test
    void shouldReturnEmptyPageWhenThereIsNoInactivePerson() {
        insertActiveStaffMember(jdbcTemplate, "Ativa", "ativa@ifpb.edu.br");

        Page<User> inactive = queryService.list(null, "INATIVOS", 0, 20, null);

        assertThat(inactive.getContent()).isEmpty();
        assertThat(inactive.getTotalElements()).isZero();
    }

    @Test
    void shouldSearchByPartOfEmailAndByNameIgnoringAccent() {
        insertActiveStaffMember(jdbcTemplate, "Carla Mendes", "assistente@ifpb.edu.br");
        insertActiveStaffMember(jdbcTemplate, "Mônica Souza", "monica.souza@ifpb.edu.br");
        insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");

        assertThat(queryService.list("assistente@", null, 0, 20, null).getContent())
                .extracting(User::getName).containsExactly("Carla Mendes");
        assertThat(queryService.list("MONICA", null, 0, 20, null).getContent())
                .extracting(User::getName).containsExactly("Mônica Souza");
    }

    @Test
    void shouldRejectOtherSortOrders() {
        assertThatThrownBy(() -> queryService.list(null, null, 0, 20, "email,asc"))
                .isInstanceOf(FieldValidationException.class)
                .satisfies(ex -> assertThat(((FieldValidationException) ex).getFields()).containsKey("sort"));
        assertThatThrownBy(() -> queryService.list(null, null, 0, 20, "name,desc"))
                .isInstanceOf(FieldValidationException.class);
    }

    @Test
    void shouldFindStaffMemberAndRejectOtherProfilesAndUnknownIds() {
        UUID staffId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        UUID teacherUserId = jdbcTemplate.queryForObject(
                "SELECT user_id FROM teachers WHERE id = ?", UUID.class,
                DatabaseTestSupport.insertTeacher(jdbcTemplate, "professor@ifpb.edu.br"));

        assertThat(queryService.getById(staffId).getName()).isEqualTo("Ana Paula");
        assertThatThrownBy(() -> queryService.getById(teacherUserId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Pessoa não encontrada.");
        assertThatThrownBy(() -> queryService.getById(UUID.randomUUID()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldListDistinctJobTitlesAlphabetically() {
        insertStaffMember(jdbcTemplate, "A", "a@ifpb.edu.br", "Psicopedagoga", "ACTIVE");
        insertStaffMember(jdbcTemplate, "B", "b@ifpb.edu.br", "Psicopedagoga", "ACTIVE");
        insertStaffMember(jdbcTemplate, "C", "c@ifpb.edu.br", "Assistente estudantil", "INACTIVE");

        assertThat(queryService.listJobTitles()).containsExactly("Assistente estudantil", "Psicopedagoga");
    }
}
