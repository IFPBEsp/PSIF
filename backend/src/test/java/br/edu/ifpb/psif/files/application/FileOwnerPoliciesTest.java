package br.edu.ifpb.psif.files.application;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.edu.ifpb.psif.files.domain.FileKind;
import br.edu.ifpb.psif.users.domain.User;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitarios do registro de politicas por tipo de dono.
 */
class FileOwnerPoliciesTest {

    @Test
    void shouldFindRegisteredType() {
        FileOwnerPolicy policy = policy("STUDENT_PHOTO");

        FileOwnerPolicies policies = new FileOwnerPolicies(List.of(policy));

        assertThat(policies.find("STUDENT_PHOTO")).containsSame(policy);
    }

    @Test
    void shouldNotFindUnknownOrMissingType() {
        FileOwnerPolicies policies = new FileOwnerPolicies(List.of(policy("STUDENT_PHOTO")));

        assertThat(policies.find("TEACHER_PHOTO")).isEmpty();
        assertThat(policies.find("student_photo")).isEmpty();
        assertThat(policies.find(null)).isEmpty();
    }

    @Test
    void shouldRejectDuplicateType() {
        assertThatThrownBy(() -> new FileOwnerPolicies(List.of(policy("STUDENT_PHOTO"), policy("STUDENT_PHOTO"))))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldRejectMalformedType() {
        assertThatThrownBy(() -> new FileOwnerPolicies(List.of(policy("student-photo"))))
                .isInstanceOf(IllegalStateException.class);
    }

    static FileOwnerPolicy policy(String type) {
        return new FileOwnerPolicy() {
            @Override
            public String type() {
                return type;
            }

            @Override
            public FileKind kind() {
                return FileKind.ATTACHMENT;
            }

            @Override
            public boolean canView(User user, UUID ownerId) {
                return true;
            }

            @Override
            public boolean canManage(User user, UUID ownerId) {
                return true;
            }
        };
    }
}
