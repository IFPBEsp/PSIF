"use server";

import { sendCourseCommand } from "@/features/courses/api/course-command";
import { courseRequestSchema } from "@/features/courses/schemas/course-form.schema";
import type { Course } from "@/features/courses/types/course.types";
import { getCreateCourseUrl } from "@/generated/api/cursos/cursos";
import { runAction, type ActionResult } from "@/shared/lib/api/action-result";
import { invalidInputError } from "@/shared/lib/forms/invalid-input-error";

export async function createCourseAction(input: unknown): Promise<ActionResult<Course>> {
  return runAction(async () => {
    const parsed = courseRequestSchema.safeParse(input);

    if (!parsed.success) {
      throw invalidInputError(parsed.error);
    }

    return sendCourseCommand<Course>(getCreateCourseUrl(), {
      method: "POST",
      body: JSON.stringify(parsed.data),
    });
  });
}
