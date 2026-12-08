import type { AuthenticatedUser } from "@/features/auth/types/session";

/**
 * Verifica se o usuário autenticado possui uma permissão.
 * <p>
 * Função pura: não depende de estado global nem de requisições. Recebe o usuário da
 * identidade e o identificador de permissão, retornando verdadeiro apenas quando a
 * permissão está na lista do usuário.
 *
 * @param user usuário autenticado, pode ter lista vazia de permissões
 * @param permission identificador da permissão, ex. `STUDENTS_VIEW`
 * @return verdadeiro quando o usuário possui a permissão
 */
export function can(user: Pick<AuthenticatedUser, "permissions">, permission: string): boolean {
  return user.permissions.includes(permission);
}

/**
 * Verifica se o usuário não possui uma permissão.
 *
 * @param user usuário autenticado
 * @param permission identificador da permissão
 * @return verdadeiro quando o usuário não possui a permissão
 */
export function cannot(user: Pick<AuthenticatedUser, "permissions">, permission: string): boolean {
  return !can(user, permission);
}
