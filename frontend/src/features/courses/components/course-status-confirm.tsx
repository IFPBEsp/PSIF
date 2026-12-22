"use client";

import { useRouter } from "next/navigation";

import { inactivateCourseAction } from "@/features/courses/api/inactivate-course.action";
import { reactivateCourseAction } from "@/features/courses/api/reactivate-course.action";
import type { CourseStatusChange } from "@/features/courses/components/course-row-actions";
import {
  COURSE_INACTIVATED_MESSAGE,
  COURSE_REACTIVATED_MESSAGE,
  INACTIVATE_COURSE_CONSEQUENCE,
  INACTIVATE_COURSE_LABEL,
  REACTIVATE_COURSE_CONSEQUENCE,
  REACTIVATE_COURSE_LABEL,
  inactivateCourseTitle,
  reactivateCourseTitle,
} from "@/features/courses/constants/course-messages";
import type { Course } from "@/features/courses/types/course.types";
import { ConfirmDialog } from "@/shared/components/confirm-dialog";
import { notify } from "@/shared/lib/notify";

export type CourseStatusTarget = Readonly<{
  course: Course;
  change: CourseStatusChange;
}>;

const confirmations = {
  inactivate: {
    title: inactivateCourseTitle,
    consequence: INACTIVATE_COURSE_CONSEQUENCE,
    confirmLabel: INACTIVATE_COURSE_LABEL,
    pendingLabel: "Inativando…",
    tone: "danger",
    action: inactivateCourseAction,
    success: COURSE_INACTIVATED_MESSAGE,
  },
  reactivate: {
    title: reactivateCourseTitle,
    consequence: REACTIVATE_COURSE_CONSEQUENCE,
    confirmLabel: REACTIVATE_COURSE_LABEL,
    pendingLabel: "Reativando…",
    tone: "default",
    action: reactivateCourseAction,
    success: COURSE_REACTIVATED_MESSAGE,
  },
} as const;

type CourseStatusConfirmProps = Readonly<{
  target: CourseStatusTarget | null;
  open: boolean;
  onOpenChange: (open: boolean) => void;
}>;

export function CourseStatusConfirm({ target, open, onOpenChange }: CourseStatusConfirmProps) {
  const router = useRouter();

  if (!target) {
    return null;
  }

  const confirmation = confirmations[target.change];

  return (
    <ConfirmDialog
      open={open}
      onOpenChange={onOpenChange}
      title={confirmation.title(target.course.code)}
      consequence={confirmation.consequence}
      confirmLabel={confirmation.confirmLabel}
      pendingLabel={confirmation.pendingLabel}
      tone={confirmation.tone}
      onConfirm={async () => {
        const result = await confirmation.action(target.course.id);

        if (result.ok) {
          notify.success(confirmation.success);
          router.refresh();
        }

        return result;
      }}
    />
  );
}
