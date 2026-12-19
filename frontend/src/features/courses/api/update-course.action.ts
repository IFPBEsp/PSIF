"use server";

import { COURSE_NOT_FOUND_ERROR, sendCourseCommand } from "@/features/courses/api/course-command";
import { isCourseId } from "@/features/courses/lib/course-id";
import { courseRequestSchema } from "@/features/courses/schemas/course-form.schema";
import type { Course } from "@/features/courses/types/course.types";
import { getUpdateCourseUrl } from "@/generated/api/cursos/cursos";
import { runAction, type ActionResult } from "@/shared/lib/api/action-result";
import { invalidInputError } from "@/shared/lib/forms/invalid-input-error";

export async function updateCourseAction(
  id: unknown,
  input: unknown,
): Promise<ActionResult<Course>> {
  return runAction(async () => {
    if (!isCourseId(id)) {
      throw COURSE_NOT_FOUND_ERROR;
    }

    const parsed = courseRequestSchema.safeParse(input);

    if (!parsed.success) {
      throw invalidInputError(parsed.error);
    }

    return sendCourseCommand<Course>(getUpdateCourseUrl(id), {
      method: "PUT",
      body: JSON.stringify(parsed.data),
    });
  });
}
