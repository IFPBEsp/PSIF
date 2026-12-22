import Link from "next/link";
import type { ReactNode } from "react";

import {
  COURSE_FIELD_LABELS,
  COURSE_STATUS_LABELS,
} from "@/features/courses/constants/course-messages";
import { isCourseActive, type Course } from "@/features/courses/types/course.types";
import type { DataTableColumn } from "@/shared/components/list/data-table";
import { StatusBadge } from "@/shared/components/status-badge";

export const ACTIONS_COLUMN_HEADER = "Ações";

export const courseSkeletonColumns = [
  { id: "code", header: COURSE_FIELD_LABELS.code },
  { id: "name", header: COURSE_FIELD_LABELS.name },
  { id: "seriesCount", header: COURSE_FIELD_LABELS.seriesCount },
  { id: "status", header: "Situação" },
] as const;

export function CourseStatusBadge({ course }: Readonly<{ course: Course }>) {
  const active = isCourseActive(course);

  return (
    <StatusBadge
      tone={active ? "success" : "neutral"}
      label={active ? COURSE_STATUS_LABELS.ACTIVE : COURSE_STATUS_LABELS.INACTIVE}
    />
  );
}

export function seriesCountLabel(count: number): string {
  return count === 1 ? "1 série" : `${count} séries`;
}

export type CourseEditHref = ((course: Course) => string) | null;

/** Sigla como link para a edição (célula-chave do §11.8); sem permissão de editar, só o texto. */
function CourseCode({ course, editHref }: Readonly<{ course: Course; editHref: CourseEditHref }>) {
  if (!editHref) {
    return <span className="text-primary font-semibold">{course.code}</span>;
  }

  return (
    <Link
      href={editHref(course)}
      className="text-primary focus-visible:ring-ring rounded-sm font-semibold underline-offset-4 hover:underline focus-visible:ring-2 focus-visible:outline-none"
    >
      {course.code}
    </Link>
  );
}

export function buildCourseColumns(
  renderActions: ((course: Course) => ReactNode) | null,
  editHref: CourseEditHref,
): DataTableColumn<Course>[] {
  const columns: DataTableColumn<Course>[] = [
    {
      id: "code",
      header: COURSE_FIELD_LABELS.code,
      cell: (course) => <CourseCode course={course} editHref={editHref} />,
    },
    { id: "name", header: COURSE_FIELD_LABELS.name, cell: (course) => course.name },
    {
      id: "seriesCount",
      header: COURSE_FIELD_LABELS.seriesCount,
      className: "text-right tabular-nums",
      cell: (course) => course.seriesCount,
    },
    {
      id: "status",
      header: "Situação",
      cell: (course) => <CourseStatusBadge course={course} />,
    },
  ];

  if (renderActions) {
    columns.push({
      id: "actions",
      header: ACTIONS_COLUMN_HEADER,
      hideHeader: true,
      className: "text-right",
      cell: renderActions,
    });
  }

  return columns;
}

type CourseCardProps = Readonly<{
  course: Course;
  editHref: CourseEditHref;
  actions: ReactNode;
}>;

export function CourseCard({ course, editHref, actions }: CourseCardProps) {
  return (
    <article className="flex flex-col gap-3 p-4">
      <div className="flex items-start justify-between gap-3">
        <div className="flex min-w-0 flex-col gap-1">
          <h3 className="text-body">
            <CourseCode course={course} editHref={editHref} />
          </h3>
          <p className="text-body">{course.name}</p>
          <p className="text-small text-ink-700">{seriesCountLabel(course.seriesCount)}</p>
        </div>
        <CourseStatusBadge course={course} />
      </div>
      {actions}
    </article>
  );
}
