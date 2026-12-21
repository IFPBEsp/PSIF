package br.edu.ifpb.psif.staff.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.DatabaseTestSupport;
import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.staff.application.StaffCommandService.CreatedStaffMember;
import br.edu.ifpb.psif.shared.error.ConflictException;
import br.edu.ifpb.psif.shared.error.FieldValidationException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.users.application.CredentialService;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;
import br.edu.ifpb.psif.users.domain.UserStatus;

import static br.edu.ifpb.psif.staff.StaffTestSupport.insertActiveStaffMember;
import static br.edu.ifpb.psif.staff.StaffTestSupport.insertStaffMember;

/**
 * Testes de integração do cadastro, da edição, da inativação e da reativação da equipe com PostgreSQL real.
 */
@SpringBootTest(properties = {
        "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
        "psif.auth.bootstrap.enabled=false"
})
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class StaffCommandServiceIT {

    private static final String LAST_ACTIVE = "Esta é a última pessoa ativa com o perfil Psicopedagoga. "
            + "Garanta outra pessoa ativa antes de inativar esta.";

    @Autowired
    private StaffCommandService commandService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository users;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private CredentialService credentials;

    @AfterEach
    void cleanUpCommittedRows() {
        jdbcTemplate.update("DELETE FROM user_sessions");
        jdbcTemplate.update("DELETE FROM students");
        jdbcTemplate.update("DELETE FROM teachers");
        jdbcTemplate.update("UPDATE users SET created_by = NULL, updated_by = NULL");
        jdbcTemplate.update("DELETE FROM users");
    }

    @Test
    @Transactional
    void shouldCreateStaffMemberAwaitingFirstAccessWithCreatorAndHashedPassword() {
        UUID actorId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");

        CreatedStaffMember created = commandService.create(new SaveStaffMemberCommand(
                "  Carla Mendes ", " Assistente estudantil ", " Carla.Mendes@IFPB.edu.br "), "provisoria1",
                actorId);

        User member = created.member();
        assertThat(created.provisionalPassword()).isEqualTo("provisoria1");
        assertThat(member.getName()).isEqualTo("Carla Mendes");
        assertThat(member.getJobTitle()).isEqualTo("Assistente estudantil");
        assertThat(member.getEmail()).isEqualTo("carla.mendes@ifpb.edu.br");
        assertThat(member.getRole()).isEqualTo(UserRole.PSYCHOPEDAGOGUE);
        assertThat(member.getStatus()).isEqualTo(UserStatus.AWAITING_FIRST_ACCESS);
        assertThat(member.getCreatedAt()).isNotNull();
        assertThat(member.getCreatedBy().getId()).isEqualTo(actorId);
        assertThat(member.getUpdatedAt()).isNull();

        String storedHash = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM users WHERE id = ?", String.class, member.getId());
        assertThat(storedHash).isNotEqualTo("provisoria1");
        assertThat(passwordEncoder.matches("provisoria1", storedHash)).isTrue();
    }

    @Test
    @Transactional
    void shouldRejectEmailOutsideDomainAndInvalidPasswordInTheField() {
        UUID actorId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");

        assertThatThrownBy(() -> commandService.create(
                new SaveStaffMemberCommand("Pessoa", "Psicopedagoga", "pessoa@gmail.com"), "provisoria1", actorId))
                .isInstanceOf(FieldValidationException.class)
                .satisfies(ex -> assertThat(((FieldValidationException) ex).getFields())
                        .containsEntry("email", "Use um e-mail institucional com o domínio @ifpb.edu.br."));
        assertThatThrownBy(() -> commandService.create(new SaveStaffMemberCommand(
                "Pessoa", "Psicopedagoga", "pessoa@academico.ifpb.edu.br"), "provisoria1", actorId))
                .isInstanceOf(FieldValidationException.class);

        for (String invalid : List.of("abc12", "abcdefgh", "12345678")) {
            assertThatThrownBy(() -> commandService.create(
                    new SaveStaffMemberCommand("Pessoa", "Psicopedagoga", "pessoa@ifpb.edu.br"), invalid, actorId))
                    .isInstanceOf(FieldValidationException.class)
                    .satisfies(ex -> assertThat(((FieldValidationException) ex).getFields()).containsEntry(
                            "password",
                            "A senha deve ter no mínimo 8 caracteres, com letras e números. Corrija e salve de novo."));
        }
    }

    @Test
    @Transactional
    void shouldRejectEmailAlreadyUsedByAnyProfileIgnoringCase() {
        UUID actorId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        DatabaseTestSupport.insertTeacher(jdbcTemplate, "professor@ifpb.edu.br");

        assertThatThrownBy(() -> commandService.create(new SaveStaffMemberCommand(
                "Pessoa", "Psicopedagoga", "PROFESSOR@ifpb.edu.br"), "provisoria1", actorId))
                .isInstanceOf(ConflictException.class)
                .satisfies(ex -> assertThat(((ConflictException) ex).getFields()).containsEntry(
                        "email", "Já existe uma conta com este e-mail. Use outro e-mail e salve de novo."));
    }

    @Test
    void shouldTranslateConcurrentDuplicateEmailToConflictNeverServerError() throws Exception {
        UUID actorId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");

        List<Throwable> failures = runConcurrently(
                () -> commandService.create(new SaveStaffMemberCommand(
                        "Pessoa Um", "Psicopedagoga", "mesmo@ifpb.edu.br"), "provisoria1", actorId),
                () -> commandService.create(new SaveStaffMemberCommand(
                        "Pessoa Dois", "Psicopedagoga", "mesmo@ifpb.edu.br"), "provisoria1", actorId));

        assertThat(failures).hasSize(1);
        assertThat(failures.get(0)).isInstanceOf(ConflictException.class);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = 'mesmo@ifpb.edu.br'", Integer.class)).isEqualTo(1);
    }

    @Test
    @Transactional
    void shouldUpdateProfileKeepingStatusAndCreationAndAllowingOwnEmail() {
        UUID creatorId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        UUID editorId = insertActiveStaffMember(jdbcTemplate, "Beatriz", "beatriz@ifpb.edu.br");
        User created = commandService.create(new SaveStaffMemberCommand(
                "Carla", "Psicopedagoga", "carla@ifpb.edu.br"), "provisoria1", creatorId).member();
        entityManager.clear();

        User updated = commandService.update(
                created.getId(),
                new SaveStaffMemberCommand("Carla Mendes", "Assistente estudantil", "CARLA@ifpb.edu.br"),
                editorId);

        assertThat(updated.getName()).isEqualTo("Carla Mendes");
        assertThat(updated.getJobTitle()).isEqualTo("Assistente estudantil");
        assertThat(updated.getEmail()).isEqualTo("carla@ifpb.edu.br");
        assertThat(updated.getStatus()).isEqualTo(UserStatus.AWAITING_FIRST_ACCESS);
        assertThat(updated.getCreatedAt()).isEqualTo(created.getCreatedAt());
        assertThat(updated.getCreatedBy().getId()).isEqualTo(creatorId);
        assertThat(updated.getUpdatedAt()).isNotNull();
        assertThat(updated.getUpdatedBy().getId()).isEqualTo(editorId);
    }

    @Test
    @Transactional
    void shouldRejectEmailOfAnotherAccountAndUnknownOrOtherProfileIds() {
        UUID actorId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        UUID otherId = insertActiveStaffMember(jdbcTemplate, "Beatriz", "beatriz@ifpb.edu.br");
        UUID studentUserId = DatabaseTestSupport.insertUser(jdbcTemplate, "STUDENT", "aluno@academico.ifpb.edu.br");

        assertThatThrownBy(() -> commandService.update(
                otherId, new SaveStaffMemberCommand("Beatriz", "Psicopedagoga", "ana@ifpb.edu.br"), actorId))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> commandService.update(
                studentUserId, new SaveStaffMemberCommand("X", "Psicopedagoga", "x@ifpb.edu.br"), actorId))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> commandService.update(
                UUID.randomUUID(), new SaveStaffMemberCommand("X", "Psicopedagoga", "x@ifpb.edu.br"), actorId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @Transactional
    void shouldRefuseSelfInactivation() {
        UUID actorId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        insertActiveStaffMember(jdbcTemplate, "Beatriz", "beatriz@ifpb.edu.br");

        assertThatThrownBy(() -> commandService.inactivate(actorId, actorId))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Você não pode inativar a própria conta. Peça a outra pessoa da equipe.")
                .satisfies(ex -> assertThat(((BusinessRuleException) ex).getFields()).isNullOrEmpty());
        assertThat(statusOf(actorId)).isEqualTo("ACTIVE");
    }

    @Test
    @Transactional
    void shouldRefuseInactivatingTheLastActivePerson() {
        UUID onlyActive = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        UUID awaitingActor = insertStaffMember(
                jdbcTemplate, "Nova", "nova@ifpb.edu.br", "Psicopedagoga", "AWAITING_FIRST_ACCESS");

        assertThatThrownBy(() -> commandService.inactivate(onlyActive, awaitingActor))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage(LAST_ACTIVE);
        assertThat(statusOf(onlyActive)).isEqualTo("ACTIVE");
    }

    @Test
    void shouldInactivateAnotherPersonRevokingSessionsOnlyOnce() {
        UUID actorId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        UUID targetId = insertActiveStaffMember(jdbcTemplate, "Beatriz", "beatriz@ifpb.edu.br");
        sessionService.create(users.findById(targetId).orElseThrow());

        User inactivated = commandService.inactivate(targetId, actorId);

        assertThat(inactivated.getStatus()).isEqualTo(UserStatus.INACTIVE);
        assertThat(inactivated.getUpdatedBy().getId()).isEqualTo(actorId);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_sessions WHERE user_id = ? AND revoked_at IS NULL",
                Integer.class, targetId)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT revocation_reason FROM user_sessions WHERE user_id = ?", String.class, targetId))
                .isEqualTo("ACCOUNT_DISABLED");

        var firstUpdate = inactivated.getUpdatedAt();
        User again = commandService.inactivate(targetId, actorId);
        assertThat(again.getStatus()).isEqualTo(UserStatus.INACTIVE);
        assertThat(again.getUpdatedAt()).isEqualTo(firstUpdate);
    }

    @Test
    void shouldKeepOneActivePersonWhenTwoPeopleInactivateEachOtherAtTheSameTime() throws Exception {
        UUID a = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        UUID b = insertActiveStaffMember(jdbcTemplate, "Beatriz", "beatriz@ifpb.edu.br");

        List<Throwable> failures = runConcurrently(
                () -> commandService.inactivate(b, a),
                () -> commandService.inactivate(a, b));

        assertThat(failures).hasSize(1);
        assertThat(failures.get(0)).isInstanceOf(BusinessRuleException.class).hasMessage(LAST_ACTIVE);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE role = 'PSYCHOPEDAGOGUE' AND status = 'ACTIVE'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    @Transactional
    void shouldReactivateToActiveOrAwaitingDependingOnFirstAccess() {
        UUID actorId = insertActiveStaffMember(jdbcTemplate, "Ana Paula", "ana@ifpb.edu.br");
        UUID usedToLogIn = insertStaffMember(jdbcTemplate, "Beatriz", "beatriz@ifpb.edu.br", "Psicopedagoga", "INACTIVE");
        UUID neverLoggedIn = insertStaffMember(
                jdbcTemplate, "Carla", "carla@ifpb.edu.br", "Psicopedagoga", "AWAITING_FIRST_ACCESS");
        jdbcTemplate.update("UPDATE users SET status = 'INACTIVE' WHERE id = ?", neverLoggedIn);

        assertThat(commandService.reactivate(usedToLogIn, actorId).getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(commandService.reactivate(neverLoggedIn, actorId).getStatus())
                .isEqualTo(UserStatus.AWAITING_FIRST_ACCESS);

        User unchanged = commandService.reactivate(actorId, actorId);
        assertThat(unchanged.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(unchanged.getUpdatedAt()).isNull();
    }

    @Test
    void shouldNotUndoInactivationWhenPasswordIsResetAtTheSameTime() throws Exception {
        for (int round = 0; round < 5; round++) {
            cleanUpCommittedRows();
            UUID a = insertActiveStaffMember(jdbcTemplate, "Ana " + round, "ana" + round + "@ifpb.edu.br");
            UUID b = insertActiveStaffMember(jdbcTemplate, "Bia " + round, "bia" + round + "@ifpb.edu.br");
            UUID c = insertActiveStaffMember(jdbcTemplate, "Carla " + round, "carla" + round + "@ifpb.edu.br");

            runConcurrently(
                    () -> commandService.inactivate(c, a),
                    () -> credentials.resetPassword(b, c, null));

            assertThat(jdbcTemplate.queryForObject("SELECT status FROM users WHERE id = ?", String.class, c))
                    .as("rodada %d", round).isEqualTo("INACTIVE");
        }
    }

    @Test
    void shouldKeepEditionWhenPasswordIsResetAtTheSameTime() throws Exception {
        for (int round = 0; round < 5; round++) {
            cleanUpCommittedRows();
            UUID a = insertActiveStaffMember(jdbcTemplate, "Ana " + round, "ana" + round + "@ifpb.edu.br");
            UUID c = insertActiveStaffMember(jdbcTemplate, "Carla " + round, "carla" + round + "@ifpb.edu.br");

            String editedName = "Carla Editada " + round;
            String email = "carla" + round + "@ifpb.edu.br";
            List<Throwable> failures = runConcurrently(
                    () -> commandService.update(
                            c, new SaveStaffMemberCommand(editedName, "Assistente estudantil", email), a),
                    () -> credentials.resetPassword(a, c, null));

            assertThat(failures).isEmpty();
            assertThat(jdbcTemplate.queryForMap("SELECT name, status FROM users WHERE id = ?", c))
                    .as("rodada %d", round)
                    .containsEntry("name", editedName)
                    .containsEntry("status", "AWAITING_FIRST_ACCESS");
        }
    }

    @Test
    void shouldKeepOneActivePersonWhenTwoPeopleResetEachOtherAtTheSameTime() throws Exception {
        for (int round = 0; round < 5; round++) {
            cleanUpCommittedRows();
            UUID a = insertActiveStaffMember(jdbcTemplate, "Ana " + round, "ana" + round + "@ifpb.edu.br");
            UUID b = insertActiveStaffMember(jdbcTemplate, "Bia " + round, "bia" + round + "@ifpb.edu.br");

            List<Throwable> failures = runConcurrently(
                    () -> credentials.resetPassword(a, b, null),
                    () -> credentials.resetPassword(b, a, null));

            assertThat(failures).as("rodada %d", round).hasSize(1);
            assertThat(activeCountOf(a, b)).as("rodada %d", round).isEqualTo(1);
        }
    }

    @Test
    void shouldKeepOneActivePersonWhenOneInactivatesWhileTheOtherResets() throws Exception {
        for (int round = 0; round < 5; round++) {
            cleanUpCommittedRows();
            UUID a = insertActiveStaffMember(jdbcTemplate, "Ana " + round, "ana" + round + "@ifpb.edu.br");
            UUID b = insertActiveStaffMember(jdbcTemplate, "Bia " + round, "bia" + round + "@ifpb.edu.br");

            List<Throwable> failures = runConcurrently(
                    () -> commandService.inactivate(b, a),
                    () -> credentials.resetPassword(b, a, null));

            assertThat(failures).as("rodada %d", round).hasSize(1);
            assertThat(activeCountOf(a, b)).as("rodada %d", round).isEqualTo(1);
        }
    }

    private int activeCountOf(UUID first, UUID second) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE id IN (?, ?) AND status = 'ACTIVE'", Integer.class, first, second);
    }

    private String statusOf(UUID id) {
        entityManager.flush();
        return jdbcTemplate.queryForObject("SELECT status FROM users WHERE id = ?", String.class, id);
    }

    private List<Throwable> runConcurrently(Callable<?> first, Callable<?> second) throws Exception {
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Throwable> failures = new ArrayList<>();

        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            List<Future<?>> futures = new ArrayList<>();
            for (Callable<?> task : List.of(first, second)) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    start.await();
                    return task.call();
                }));
            }
            ready.await();
            start.countDown();

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (ExecutionException exception) {
                    failures.add(exception.getCause());
                }
            }
        }

        return failures;
    }
}
