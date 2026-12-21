import { z } from "zod";

import {
  CODE_TOO_LONG_MESSAGE,
  COURSE_FIELD_LABELS,
  NAME_TOO_LONG_MESSAGE,
  SERIES_COUNT_RANGE_MESSAGE,
  requiredFieldMessage,
} from "@/features/courses/constants/course-messages";

export const CODE_MAX_LENGTH = 10;
export const NAME_MAX_LENGTH = 150;
export const MIN_SERIES_COUNT = 1;
export const MAX_SERIES_COUNT = 4;

const DIGITS_PATTERN = /^\d+$/;

const codeSchema = z
  .string(requiredFieldMessage(COURSE_FIELD_LABELS.code))
  .trim()
  .min(1, { message: requiredFieldMessage(COURSE_FIELD_LABELS.code), abort: true })
  .max(CODE_MAX_LENGTH, CODE_TOO_LONG_MESSAGE);

const nameSchema = z
  .string(requiredFieldMessage(COURSE_FIELD_LABELS.name))
  .trim()
  .min(1, { message: requiredFieldMessage(COURSE_FIELD_LABELS.name), abort: true })
  .max(NAME_MAX_LENGTH, NAME_TOO_LONG_MESSAGE);

const seriesCountNumberSchema = z
  .number(requiredFieldMessage(COURSE_FIELD_LABELS.seriesCount))
  .int(SERIES_COUNT_RANGE_MESSAGE)
  .min(MIN_SERIES_COUNT, SERIES_COUNT_RANGE_MESSAGE)
  .max(MAX_SERIES_COUNT, SERIES_COUNT_RANGE_MESSAGE);

const seriesCountTextSchema = z
  .string(requiredFieldMessage(COURSE_FIELD_LABELS.seriesCount))
  .trim()
  .min(1, { message: requiredFieldMessage(COURSE_FIELD_LABELS.seriesCount), abort: true })
  .regex(DIGITS_PATTERN, SERIES_COUNT_RANGE_MESSAGE)
  .transform(Number)
  .pipe(seriesCountNumberSchema);

export const courseFormSchema = z.object({
  code: codeSchema,
  name: nameSchema,
  seriesCount: seriesCountTextSchema,
});

export const courseRequestSchema = z.object({
  code: codeSchema,
  name: nameSchema,
  seriesCount: seriesCountNumberSchema,
});

export type CourseFormValues = z.input<typeof courseFormSchema>;

export type CourseFormOutput = z.output<typeof courseFormSchema>;

export const emptyCourseFormValues: CourseFormValues = { code: "", name: "", seriesCount: "" };
