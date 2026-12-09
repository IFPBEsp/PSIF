import type { GuardianStudentResponse } from "@/generated/api/schemas";

export type GuardianStudent = {
  id: string;
  name: string;
  className: string | null;
};

export type SelectedStudentChoice = {
  userId: string;
  studentId: string;
};

export type GuardianStudentsContext = {
  userId: string;
  students: GuardianStudent[];
  selected: GuardianStudent | null;
};

export function toGuardianStudent(response: GuardianStudentResponse): GuardianStudent {
  return {
    id: response.id ?? "",
    name: response.name ?? "",
    className: response.className ?? null,
  };
}
