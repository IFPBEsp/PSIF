import { BookOpen, Presentation, Puzzle, School, UsersRound, type LucideIcon } from "lucide-react";

import { can } from "@/features/auth/lib/permissions";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { userRoles, type UserRole } from "@/features/auth/types/user-role";
import type { IconName } from "@/shared/components/icon";

export type NavigationIcon = IconName | LucideIcon;

export type NavigationItem = {
  id: string;
  label: string;
  href: string;
  icon: NavigationIcon;
  activeIcon?: IconName;
  roles: readonly UserRole[];
  permission?: string;
  available: boolean;
  /** Falso quando a seção não tem página de detalhe em `/<seção>/[id]`; o breadcrumb pula o id. */
  hasDetailPage?: boolean;
};

export const navigationItems: readonly NavigationItem[] = [
  {
    id: "home",
    label: "Início",
    href: "/",
    icon: "psif-inicio",
    activeIcon: "psif-inicio-ativo",
    roles: userRoles,
    available: true,
  },
  {
    id: "students",
    label: "Alunos",
    href: "/students",
    icon: "psif-alunos",
    activeIcon: "psif-alunos-ativo",
    roles: ["PSYCHOPEDAGOGUE", "TEACHER"],
    permission: "STUDENTS_LIST",
    available: false,
  },
  {
    id: "my-profile",
    label: "Meu perfil",
    href: "/profile",
    icon: "psif-perfil",
    roles: ["STUDENT"],
    permission: "STUDENTS_VIEW",
    available: true,
  },
  {
    id: "student-profile",
    label: "Perfil do aluno",
    href: "/profile",
    icon: "psif-perfil",
    roles: ["GUARDIAN"],
    permission: "STUDENTS_VIEW",
    available: true,
  },
  {
    id: "classes",
    label: "Turmas",
    href: "/classes",
    icon: School,
    roles: ["PSYCHOPEDAGOGUE", "TEACHER"],
    permission: "CLASSES_VIEW",
    available: false,
  },
  {
    id: "teachers",
    label: "Professores",
    href: "/teachers",
    icon: Presentation,
    roles: ["PSYCHOPEDAGOGUE"],
    permission: "TEACHERS_VIEW",
    available: false,
  },
  {
    id: "difficulties",
    label: "Dificuldades",
    href: "/difficulties",
    icon: Puzzle,
    roles: ["PSYCHOPEDAGOGUE"],
    permission: "DIFFICULTIES_VIEW",
    available: true,
    hasDetailPage: false,
  },
  {
    id: "courses",
    label: "Cursos",
    href: "/courses",
    icon: BookOpen,
    roles: ["PSYCHOPEDAGOGUE"],
    permission: "COURSES_VIEW",
    available: true,
    hasDetailPage: false,
  },
  {
    id: "staff",
    label: "Equipe",
    href: "/staff",
    icon: UsersRound,
    roles: ["PSYCHOPEDAGOGUE"],
    permission: "STAFF_VIEW",
    available: true,
    hasDetailPage: false,
  },
];

export type UserMenuItem = {
  id: string;
  label: string;
  href: string;
  icon: IconName;
  available: boolean;
};

export const userMenuItems: readonly UserMenuItem[] = [
  {
    id: "account",
    label: "Minha conta",
    href: "/account",
    icon: "psif-perfil",
    available: false,
  },
];

export function availableUserMenuItems(
  items: readonly UserMenuItem[] = userMenuItems,
): UserMenuItem[] {
  return items.filter((item) => item.available);
}

export function menuFor(
  user: Pick<AuthenticatedUser, "role" | "permissions">,
  items: readonly NavigationItem[] = navigationItems,
): NavigationItem[] {
  return items.filter(
    (item) =>
      item.available &&
      item.roles.some((role) => role === user.role) &&
      (item.permission === undefined || can(user, item.permission)),
  );
}

export function isNavigationItemActive(pathname: string, href: string): boolean {
  if (href === "/") {
    return pathname === "/";
  }

  return pathname === href || pathname.startsWith(`${href}/`);
}

export const segmentLabels: ReadonlyMap<string, string> = new Map([
  ["new", "Novo"],
  ["edit", "Editar"],
]);

export const dynamicSegmentLabel = "Detalhes";
