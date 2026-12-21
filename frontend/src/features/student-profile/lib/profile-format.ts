import {
  NO_CLASS_LABEL,
  NO_DIFFICULTIES_LABEL,
} from "@/features/student-profile/constants/student-profile-messages";
import type {
  GuardianNameResponseRelationship,
  StudentClassResponse,
  StudentDifficultyResponse,
} from "@/generated/api/schemas";
import { formatDate } from "@/shared/utils/date";

const relationshipLabels: Readonly<Record<GuardianNameResponseRelationship, string>> = {
  MOTHER: "Mãe",
  FATHER: "Pai",
  GRANDPARENT: "Avó ou Avô",
  UNCLE_AUNT: "Tia ou Tio",
  OTHER: "Outro",
};

export function difficultiesLabel(difficulties: readonly StudentDifficultyResponse[]): string {
  return difficulties.map((difficulty) => difficulty.name).join(", ") || NO_DIFFICULTIES_LABEL;
}

export function classLabel(schoolClass: StudentClassResponse | null): string {
  return schoolClass
    ? `${gradeLabel(schoolClass.grade)} ${schoolClass.courseCode} ${schoolClass.schoolYear}`
    : NO_CLASS_LABEL;
}

export function gradeLabel(grade: number): string {
  return `${grade}º`;
}

export function ageLabel(age: number): string {
  return age === 1 ? "1 ano" : `${age} anos`;
}

export function relationshipLabel(code: GuardianNameResponseRelationship): string {
  return relationshipLabels[code];
}

export function periodLabel(start: string, end: string): string {
  return `${formatDate(start)} a ${formatDate(end)}`;
}

export function familyProfileTitle(role: string): string {
  return role === "STUDENT" ? "Meu perfil" : "Perfil do aluno";
}
