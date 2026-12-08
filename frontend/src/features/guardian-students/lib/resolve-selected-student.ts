import type {
  GuardianStudent,
  SelectedStudentChoice,
} from "@/features/guardian-students/types/guardian-student.types";

export function resolveSelectedStudent(
  students: readonly GuardianStudent[],
  choice: SelectedStudentChoice | null,
  userId: string,
): GuardianStudent | null {
  const [onlyStudent] = students;
  if (students.length === 1 && onlyStudent) {
    return onlyStudent;
  }

  if (!choice || choice.userId !== userId) {
    return null;
  }

  return findStudent(students, choice.studentId);
}

export function findStudent(
  students: readonly GuardianStudent[],
  studentId: string,
): GuardianStudent | null {
  return students.find((student) => student.id === studentId) ?? null;
}

export function canChangeStudent(students: readonly GuardianStudent[]): boolean {
  return students.length > 1;
}
