import { describeCourseAudit } from "@/features/courses/lib/course-audit";
import type { Course } from "@/features/courses/types/course.types";

type CourseAuditInfoProps = Readonly<{
  course: Course;
}>;

export function CourseAuditInfo({ course }: CourseAuditInfoProps) {
  return (
    <ul className="text-small text-ink-700 flex flex-col gap-1">
      {describeCourseAudit(course).map((line) => (
        <li key={line}>{line}</li>
      ))}
    </ul>
  );
}
