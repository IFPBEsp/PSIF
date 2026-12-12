import type { AuthenticatedUser } from "@/features/auth/types/session";

const ROLE_LABELS: Readonly<Record<string, string>> = {
  PSYCHOPEDAGOGUE: "Psicopedagoga",
  TEACHER: "Professor",
  STUDENT: "Aluno",
  GUARDIAN: "Responsável",
};

export function roleLabel(role: string): string {
  return ROLE_LABELS[role] ?? role;
}

export function userDisplayRole(user: Pick<AuthenticatedUser, "role" | "jobTitle">): string {
  return user.jobTitle?.trim() || roleLabel(user.role);
}
