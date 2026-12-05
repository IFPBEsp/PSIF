package br.edu.ifpb.psif.users.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Compara o catálogo de permissões por perfil com a matriz da seção 10 do índice de PRDs.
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

        matrix.put(UserRole.PSYCHOPEDAGOGUE, EnumSet.of(
                Permission.STUDENTS_VIEW,
                Permission.STUDENTS_MANAGE,
                Permission.STUDENTS_PROFILE_VIEW,
                Permission.STUDENTS_HEALTH_VIEW,
                Permission.STUDENTS_FOLLOW_UPS_VIEW,
                Permission.STUDENTS_CHARACTERISTICS_VIEW,
                Permission.STUDENTS_WEEKLY_PLAN_VIEW,
                Permission.SCHEDULE_VIEW,
                Permission.EVENTS_MANAGE,
                Permission.EVENTS_PARTICIPATE,
                Permission.APPOINTMENT_REQUESTS_REVIEW,
                Permission.ADAPTED_ACTIVITIES_VIEW,
                Permission.TEACHER_NOTES_VIEW,
                Permission.INFORMATION_RECEIVE,
                Permission.CLASSES_VIEW,
                Permission.CLASSES_MANAGE,
                Permission.COURSES_MANAGE,
                Permission.TEACHERS_MANAGE,
                Permission.DIFFICULTIES_MANAGE,
                Permission.TEAM_MANAGE,
                Permission.FORMS_MANAGE,
                Permission.LIBRARY_SEARCH,
                Permission.CREDENTIALS_RESET));

        matrix.put(UserRole.TEACHER, EnumSet.of(
                Permission.STUDENTS_VIEW,
                Permission.STUDENTS_PROFILE_VIEW,
                Permission.STUDENTS_CHARACTERISTICS_VIEW,
                Permission.SCHEDULE_VIEW,
                Permission.EVENTS_MANAGE,
                Permission.EVENTS_PARTICIPATE,
                Permission.ADAPTED_ACTIVITIES_VIEW,
                Permission.ADAPTED_ACTIVITIES_MANAGE,
                Permission.TEACHER_NOTES_VIEW,
                Permission.TEACHER_NOTES_CREATE,
                Permission.CLASSES_VIEW));

        matrix.put(UserRole.STUDENT, EnumSet.of(
                Permission.STUDENTS_PROFILE_VIEW,
                Permission.STUDENTS_FOLLOW_UPS_VIEW,
                Permission.STUDENTS_WEEKLY_PLAN_VIEW,
                Permission.SCHEDULE_VIEW,
                Permission.EVENTS_PARTICIPATE,
                Permission.APPOINTMENT_REQUESTS_CREATE,
                Permission.ADAPTED_ACTIVITIES_VIEW,
                Permission.INFORMATION_SEND));

        matrix.put(UserRole.GUARDIAN, EnumSet.of(
                Permission.STUDENTS_PROFILE_VIEW,
                Permission.STUDENTS_FOLLOW_UPS_VIEW,
                Permission.STUDENTS_WEEKLY_PLAN_VIEW,
                Permission.SCHEDULE_VIEW,
                Permission.EVENTS_PARTICIPATE,
                Permission.APPOINTMENT_REQUESTS_CREATE,
                Permission.ADAPTED_ACTIVITIES_VIEW,
                Permission.INFORMATION_SEND));

        return matrix;
    }
}
