package br.edu.ifpb.psif.users.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Compara o catálogo de permissões por perfil com o contrato aprovado.
 * <p>
 * Uma permissão nova só entra no contrato quando este teste e o mapa forem atualizados juntos.
 */
class RolePermissionsTest {

    private static final Map<UserRole, Set<Permission>> EXPECTED = expectedMatrix();

    @Test
    void shouldMatchTheProductMatrixForEveryRole() {
        for (UserRole role : UserRole.values()) {
            assertThat(RolePermissions.forRole(role))
                    .as("permissões do perfil %s", role)
                    .containsExactlyInAnyOrderElementsOf(EXPECTED.get(role));
        }
    }

    @Test
    void shouldGrantEveryCatalogPermissionToAtLeastOneRole() {
        Set<Permission> granted = EnumSet.noneOf(Permission.class);
        for (UserRole role : UserRole.values()) {
            granted.addAll(RolePermissions.forRole(role));
        }

        assertThat(granted).containsExactlyInAnyOrderElementsOf(EnumSet.allOf(Permission.class));
    }

    @Test
    void shouldContainExactlyThirtyThreePermissions() {
        assertThat(EnumSet.allOf(Permission.class)).containsExactlyInAnyOrder(
                Permission.STUDENTS_LIST,
                Permission.STUDENTS_VIEW,
                Permission.STUDENTS_CREATE,
                Permission.STUDENTS_UPDATE,
                Permission.STUDENTS_CHANGE_STATUS,
                Permission.STUDENTS_MANAGE_GUARDIANS,
                Permission.STUDENTS_MANAGE_AUTHORIZATION,
                Permission.STUDENTS_PRINT_RECORD,
                Permission.TEACHERS_VIEW,
                Permission.TEACHERS_CREATE,
                Permission.TEACHERS_UPDATE,
                Permission.TEACHERS_CHANGE_STATUS,
                Permission.COURSES_VIEW,
                Permission.COURSES_CREATE,
                Permission.COURSES_UPDATE,
                Permission.COURSES_CHANGE_STATUS,
                Permission.DIFFICULTIES_VIEW,
                Permission.DIFFICULTIES_CREATE,
                Permission.DIFFICULTIES_UPDATE,
                Permission.DIFFICULTIES_CHANGE_STATUS,
                Permission.STAFF_VIEW,
                Permission.STAFF_CREATE,
                Permission.STAFF_UPDATE,
                Permission.STAFF_CHANGE_STATUS,
                Permission.CLASSES_VIEW,
                Permission.CLASSES_CREATE,
                Permission.CLASSES_UPDATE,
                Permission.CLASSES_CHANGE_STATUS,
                Permission.CLASS_ASSIGNMENTS_MANAGE,
                Permission.USERS_RESET_PASSWORD,
                Permission.CHARACTERISTICS_VIEW,
                Permission.CHARACTERISTICS_UPDATE,
                Permission.CHARACTERISTICS_VIEW_HISTORY);
    }

    @Test
    void shouldReturnEmptySetForNullRole() {
        assertThat(RolePermissions.forRole(null)).isEmpty();
    }

    @Test
    void shouldReturnImmutableSets() {
        assertThat(RolePermissions.forRole(UserRole.PSYCHOPEDAGOGUE))
                .isUnmodifiable();
    }

    private static Map<UserRole, Set<Permission>> expectedMatrix() {
        Map<UserRole, Set<Permission>> matrix = new EnumMap<>(UserRole.class);

        matrix.put(UserRole.PSYCHOPEDAGOGUE, EnumSet.allOf(Permission.class));

        matrix.put(UserRole.TEACHER, EnumSet.of(
                Permission.STUDENTS_LIST,
                Permission.STUDENTS_VIEW,
                Permission.CLASSES_VIEW,
                Permission.CHARACTERISTICS_VIEW));

        matrix.put(UserRole.STUDENT, EnumSet.of(Permission.STUDENTS_VIEW));

        matrix.put(UserRole.GUARDIAN, EnumSet.of(Permission.STUDENTS_VIEW));

        return matrix;
    }
}
