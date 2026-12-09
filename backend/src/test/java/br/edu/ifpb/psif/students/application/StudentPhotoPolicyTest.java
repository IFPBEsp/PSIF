package br.edu.ifpb.psif.students.application;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.test.util.ReflectionTestUtils;

import br.edu.ifpb.psif.files.domain.FileKind;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRole;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios da politica da foto do aluno.
 */
class StudentPhotoPolicyTest {

    private StudentVisibilityService visibility;
    private StudentPhotoPolicy policy;
    private UUID studentId;

    @BeforeEach
    void setUp() {
        visibility = mock(StudentVisibilityService.class);
        policy = new StudentPhotoPolicy(visibility);
        studentId = UUID.randomUUID();
    }

    @Test
    void shouldBeAPhotoOwner() {
        assertThat(policy.type()).isEqualTo("STUDENT_PHOTO");
        assertThat(policy.kind()).isEqualTo(FileKind.PHOTO);
    }

    @ParameterizedTest
    @EnumSource(UserRole.class)
    void shouldShowPhotoToEveryoneWhoSeesTheStudent(UserRole role) {
        User user = user(role);
        when(visibility.canView(user, studentId)).thenReturn(true);

        assertThat(policy.canView(user, studentId)).isTrue();
    }

    @ParameterizedTest
    @EnumSource(UserRole.class)
    void shouldHidePhotoFromWhoDoesNotSeeTheStudent(UserRole role) {
        User user = user(role);
        when(visibility.canView(user, studentId)).thenReturn(false);

        assertThat(policy.canView(user, studentId)).isFalse();
        assertThat(policy.canManage(user, studentId)).isFalse();
    }

    @Test
    void shouldLetOnlyPsychopedagogueChangeThePhoto() {
        for (UserRole role : UserRole.values()) {
            User user = user(role);
            when(visibility.canView(user, studentId)).thenReturn(true);

            assertThat(policy.canManage(user, studentId))
                    .as(role.name())
                    .isEqualTo(role == UserRole.PSYCHOPEDAGOGUE);
        }
    }

    private static User user(UserRole role) {
        User user = User.createAwaitingFirstAccess("Pessoa", "pessoa@ifpb.edu.br", "{bcrypt}hash", role, null);
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        return user;
    }
}
