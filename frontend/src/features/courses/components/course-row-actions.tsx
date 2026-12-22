"use client";

import Link from "next/link";

import {
  EDIT_COURSE_LABEL,
  INACTIVATE_COURSE_LABEL,
  REACTIVATE_COURSE_LABEL,
} from "@/features/courses/constants/course-messages";
import { isCourseActive, type Course } from "@/features/courses/types/course.types";
import { Button } from "@/shared/components/ui/button";
import { cn } from "@/shared/lib/cn";

export type CourseStatusChange = "inactivate" | "reactivate";

type CourseRowActionsProps = Readonly<{
  course: Course;
  editHref: string | null;
  onChangeStatus: ((course: Course, change: CourseStatusChange) => void) | null;
  className?: string;
}>;

export function CourseRowActions({
  course,
  editHref,
  onChangeStatus,
  className,
}: CourseRowActionsProps) {
  const active = isCourseActive(course);

  if (!editHref && !onChangeStatus) {
    return null;
  }

  return (
    <div className={cn("flex flex-wrap items-center gap-1 md:justify-end", className)}>
      {editHref ? (
        <Button asChild variant="ghost" size="sm">
          <Link href={editHref}>
            {EDIT_COURSE_LABEL}
            <span className="sr-only"> o curso {course.code}</span>
          </Link>
        </Button>
      ) : null}
      {onChangeStatus ? (
        <Button
          type="button"
          variant={active ? "danger" : "ghost"}
          size="sm"
          onClick={() => onChangeStatus(course, active ? "inactivate" : "reactivate")}
        >
          {active ? INACTIVATE_COURSE_LABEL : REACTIVATE_COURSE_LABEL}
          <span className="sr-only"> o curso {course.code}</span>
        </Button>
      ) : null}
    </div>
  );
}
