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

export function initialsFromName(name: string): string {
  const parts = name
    .trim()
    .split(/\s+/)
    .filter((part) => part.length > 0);

  if (parts.length === 0) {
    return "?";
  }

  const first = parts[0] ?? "";
  const last = parts.length > 1 ? (parts[parts.length - 1] ?? "") : "";

  return `${first.charAt(0)}${last.charAt(0)}`.toUpperCase();
}
