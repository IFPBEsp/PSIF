package br.edu.ifpb.psif.users.domain;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Catálogo estático de permissões por perfil, derivado da matriz de permissões da seção 10 do
 * índice de PRDs.
 * <p>
 * A matriz é contrato de produto: a inclusão ou remoção de uma permissão exige alteração
 * explícita deste mapa e do teste que compara cada perfil ao conjunto esperado. O mapa não é
 * administrável em tempo de execução e não é gravado nos tokens.
 */
public final class RolePermissions {

    private static final Map<UserRole, Set<Permission>> PERMISSIONS = buildPermissions();

    private RolePermissions() {
    }

    /**
     * Retorna as permissões concedidas ao perfil.
     *
     * @param role perfil do usuário, pode ser nulo
     * @return conjunto imutável de permissões, vazio quando o perfil não é conhecido
     */
    public static Set<Permission> forRole(UserRole role) {
        if (role == null) {
            return Set.of();
        }

        return PERMISSIONS.getOrDefault(role, Set.of());
    }

    private static Map<UserRole, Set<Permission>> buildPermissions() {
        Map<UserRole, Set<Permission>> permissions = new EnumMap<>(UserRole.class);

        permissions.put(UserRole.PSYCHOPEDAGOGUE, immutable(EnumSet.of(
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
                Permission.CREDENTIALS_RESET)));

        permissions.put(UserRole.TEACHER, immutable(EnumSet.of(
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
                Permission.CLASSES_VIEW)));

        permissions.put(UserRole.STUDENT, immutable(EnumSet.of(
                Permission.STUDENTS_PROFILE_VIEW,
                Permission.STUDENTS_FOLLOW_UPS_VIEW,
                Permission.STUDENTS_WEEKLY_PLAN_VIEW,
                Permission.SCHEDULE_VIEW,
                Permission.EVENTS_PARTICIPATE,
                Permission.APPOINTMENT_REQUESTS_CREATE,
                Permission.ADAPTED_ACTIVITIES_VIEW,
                Permission.INFORMATION_SEND)));

        permissions.put(UserRole.GUARDIAN, immutable(EnumSet.of(
                Permission.STUDENTS_PROFILE_VIEW,
                Permission.STUDENTS_FOLLOW_UPS_VIEW,
                Permission.STUDENTS_WEEKLY_PLAN_VIEW,
                Permission.SCHEDULE_VIEW,
                Permission.EVENTS_PARTICIPATE,
                Permission.APPOINTMENT_REQUESTS_CREATE,
                Permission.ADAPTED_ACTIVITIES_VIEW,
                Permission.INFORMATION_SEND)));

        return Collections.unmodifiableMap(permissions);
    }

    private static Set<Permission> immutable(EnumSet<Permission> permissions) {
        return Collections.unmodifiableSet(permissions);
    }
}
