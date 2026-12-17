import type { Course } from "@/features/courses/types/course.types";
import { formatDate } from "@/shared/utils/date";

type AuditEntry = Readonly<{ label: string; at: string; by: { name: string } | null }>;

function describe({ label, at, by }: AuditEntry): string {
  const date = `${label} ${formatDate(at)}`;

  return by ? `${date} por ${by.name}` : date;
}

export function describeCourseAudit(
  course: Pick<Course, "createdAt" | "createdBy" | "updatedAt" | "updatedBy">,
): string[] {
  const lines = [describe({ label: "Criado em", at: course.createdAt, by: course.createdBy })];

  if (course.updatedAt) {
    lines.push(describe({ label: "Editado em", at: course.updatedAt, by: course.updatedBy }));
  }

  return lines;
}
