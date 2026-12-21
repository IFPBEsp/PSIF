import { z } from "zod";

const courseIdSchema = z.guid();

export function isCourseId(value: unknown): value is string {
  return courseIdSchema.safeParse(value).success;
}
