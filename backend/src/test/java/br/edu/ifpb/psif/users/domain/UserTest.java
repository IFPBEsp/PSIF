package br.edu.ifpb.psif.users.domain;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitarios das operacoes de dominio da conta de usuario.
 */
class UserTest {

    private static final UUID ACTOR_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final Instant AT = Instant.parse("2026-12-19T12:00:00.123456789Z");

    @Test
    void shouldReturnToAwaitingFirstAccessWhenPasswordIsReset() {
        User user = User.createAwaitingFirstAccess(
                "Pessoa Teste", "pessoa@ifpb.edu.br", "{bcrypt}antigo", UserRole.TEACHER, null);
        ReflectionTestUtils.setField(user, "status", UserStatus.ACTIVE);
        ReflectionTestUtils.setField(user, "firstAccessCompletedAt", Instant.now());

        user.resetPassword("{bcrypt}novo");

        assertThat(user.getPasswordHash()).isEqualTo("{bcrypt}novo");
        assertThat(user.getStatus()).isEqualTo(UserStatus.AWAITING_FIRST_ACCESS);
        assertThat(user.isAwaitingFirstAccess()).isTrue();
        assertThat(user.getFirstAccessCompletedAt()).isNull();
    }

    @Test
    void shouldCreateStaffMemberAsPsychopedagogueAwaitingFirstAccessWithCreator() {
        User user = User.createStaffMember(
                "Carla Mendes", "carla@ifpb.edu.br", "{bcrypt}hash", "Assistente estudantil", ACTOR_ID);

        assertThat(user.getRole()).isEqualTo(UserRole.PSYCHOPEDAGOGUE);
        assertThat(user.getStatus()).isEqualTo(UserStatus.AWAITING_FIRST_ACCESS);
        assertThat(user.getJobTitle()).isEqualTo("Assistente estudantil");
        assertThat(user.getCreatedById()).isEqualTo(ACTOR_ID);
        assertThat(user.getUpdatedAt()).isNull();
        assertThat(user.getUpdatedById()).isNull();
    }

    @Test
    void shouldUpdateStaffProfileKeepingStatusPasswordAndRole() {
        User user = activeStaffMember();

        user.updateStaffProfile("Carla M.", "carla.m@ifpb.edu.br", "Psicopedagoga", ACTOR_ID, AT);

        assertThat(user.getName()).isEqualTo("Carla M.");
        assertThat(user.getEmail()).isEqualTo("carla.m@ifpb.edu.br");
        assertThat(user.getJobTitle()).isEqualTo("Psicopedagoga");
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getPasswordHash()).isEqualTo("{bcrypt}hash");
        assertThat(user.getRole()).isEqualTo(UserRole.PSYCHOPEDAGOGUE);
        assertThat(user.getUpdatedById()).isEqualTo(ACTOR_ID);
        assertThat(user.getUpdatedAt()).isEqualTo(Instant.parse("2026-12-19T12:00:00.123456Z"));
    }

    @Test
    void shouldInactivateOnceKeepingFirstAccessCompletion() {
        User user = activeStaffMember();
        Instant firstAccess = user.getFirstAccessCompletedAt();

        assertThat(user.inactivate(ACTOR_ID, AT)).isTrue();
        assertThat(user.getStatus()).isEqualTo(UserStatus.INACTIVE);
        assertThat(user.getFirstAccessCompletedAt()).isEqualTo(firstAccess);
        assertThat(user.getUpdatedById()).isEqualTo(ACTOR_ID);

        UUID otherActor = UUID.randomUUID();
        assertThat(user.inactivate(otherActor, AT.plusSeconds(60))).isFalse();
        assertThat(user.getUpdatedById()).isEqualTo(ACTOR_ID);
    }

    @Test
    void shouldReactivateToActiveWhenFirstAccessWasCompleted() {
        User user = activeStaffMember();
        user.inactivate(ACTOR_ID, AT);

        assertThat(user.reactivate(ACTOR_ID, AT.plusSeconds(60))).isTrue();

        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void shouldReactivateToAwaitingFirstAccessWhenPersonNeverLoggedIn() {
        User user = User.createStaffMember(
                "Rafa", "rafa@ifpb.edu.br", "{bcrypt}hash", "Psicopedagoga", ACTOR_ID);
        user.inactivate(ACTOR_ID, AT);

        assertThat(user.reactivate(ACTOR_ID, AT.plusSeconds(60))).isTrue();

        assertThat(user.getStatus()).isEqualTo(UserStatus.AWAITING_FIRST_ACCESS);
    }

    @Test
    void shouldIgnoreReactivationOfAccountThatIsNotInactive() {
        User user = activeStaffMember();

        assertThat(user.reactivate(ACTOR_ID, AT)).isFalse();

        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getUpdatedAt()).isNull();
    }

    private static User activeStaffMember() {
        User user = User.createStaffMember(
                "Carla Mendes", "carla@ifpb.edu.br", "{bcrypt}hash", "Assistente estudantil", ACTOR_ID);
        ReflectionTestUtils.setField(user, "status", UserStatus.ACTIVE);
        ReflectionTestUtils.setField(user, "firstAccessCompletedAt", Instant.parse("2026-11-01T10:00:00Z"));
        return user;
    }
}
