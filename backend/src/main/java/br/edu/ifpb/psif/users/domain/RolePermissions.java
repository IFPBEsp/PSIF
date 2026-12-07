package br.edu.ifpb.psif.users.domain;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Catálogo estático de permissões por perfil, conforme o contrato aprovado.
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

        permissions.put(UserRole.PSYCHOPEDAGOGUE,
                immutable(EnumSet.allOf(Permission.class)));

        permissions.put(UserRole.TEACHER, immutable(EnumSet.of(
                Permission.STUDENTS_LIST,
                Permission.STUDENTS_VIEW,
                Permission.CLASSES_VIEW,
                Permission.CHARACTERISTICS_VIEW)));

        permissions.put(UserRole.STUDENT, immutable(EnumSet.of(Permission.STUDENTS_VIEW)));

        permissions.put(UserRole.GUARDIAN, immutable(EnumSet.of(Permission.STUDENTS_VIEW)));

        return Collections.unmodifiableMap(permissions);
    }

    private static Set<Permission> immutable(EnumSet<Permission> permissions) {
        return Collections.unmodifiableSet(permissions);
    }
}
