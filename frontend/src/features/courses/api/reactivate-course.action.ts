"use server";

import { COURSE_NOT_FOUND_ERROR, sendCourseCommand } from "@/features/courses/api/course-command";
import { isCourseId } from "@/features/courses/lib/course-id";
import type { Course } from "@/features/courses/types/course.types";
import { getReactivateCourseUrl } from "@/generated/api/cursos/cursos";
import { runAction, type ActionResult } from "@/shared/lib/api/action-result";

export async function reactivateCourseAction(id: unknown): Promise<ActionResult<Course>> {
  return runAction(async () => {
    if (!isCourseId(id)) {
      throw COURSE_NOT_FOUND_ERROR;
    }

    return sendCourseCommand<Course>(getReactivateCourseUrl(id), { method: "POST" });
  });
}
