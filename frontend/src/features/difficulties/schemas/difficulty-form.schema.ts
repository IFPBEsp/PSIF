import { z } from "zod";

import {
  DIFFICULTY_MAX_LENGTH_MESSAGES,
  DIFFICULTY_REQUIRED_MESSAGES,
} from "@/features/difficulties/constants/difficulty-messages";
import {
  difficultyTypes,
  type DifficultyRequestPayload,
  type DifficultyType,
} from "@/features/difficulties/types/difficulty.types";

export const DIFFICULTY_NAME_MAX_LENGTH = 150;
export const DIFFICULTY_DESCRIPTION_MAX_LENGTH = 300;

function trimToNull(value: string | null | undefined): string | null {
  if (typeof value !== "string") {
    return null;
  }

  const trimmed = value.trim();
  return trimmed.length === 0 ? null : trimmed;
}

export const difficultyFormSchema = z.object({
  name: z
    .string()
    .trim()
    .min(1, DIFFICULTY_REQUIRED_MESSAGES.name)
    .max(DIFFICULTY_NAME_MAX_LENGTH, DIFFICULTY_MAX_LENGTH_MESSAGES.name),
  type: z
    .string()
    .trim()
    .min(1, DIFFICULTY_REQUIRED_MESSAGES.type)
    .refine(
      (value): value is DifficultyType =>
        (difficultyTypes as readonly string[]).includes(value),
      DIFFICULTY_REQUIRED_MESSAGES.type,
    ),
  description: z
    .string()
    .trim()
    .min(1, DIFFICULTY_REQUIRED_MESSAGES.description)
    .max(DIFFICULTY_DESCRIPTION_MAX_LENGTH, DIFFICULTY_MAX_LENGTH_MESSAGES.description),
  characteristics: z.string(),
  moreInfo: z.string(),
});

export type DifficultyFormValues = z.input<typeof difficultyFormSchema>;
export type DifficultyFormParsedValues = z.output<typeof difficultyFormSchema>;

export const difficultyRequestSchema = z
  .object({
    name: z
      .string()
      .trim()
      .min(1, DIFFICULTY_REQUIRED_MESSAGES.name)
      .max(DIFFICULTY_NAME_MAX_LENGTH, DIFFICULTY_MAX_LENGTH_MESSAGES.name),
    type: z.enum(difficultyTypes, {
      error: DIFFICULTY_REQUIRED_MESSAGES.type,
    }),
    description: z
      .string()
      .trim()
      .min(1, DIFFICULTY_REQUIRED_MESSAGES.description)
      .max(DIFFICULTY_DESCRIPTION_MAX_LENGTH, DIFFICULTY_MAX_LENGTH_MESSAGES.description),
    characteristics: z.string().nullish(),
    moreInfo: z.string().nullish(),
  })
  .transform(
    (value): DifficultyRequestPayload => ({
      name: value.name,
      type: value.type,
      description: value.description,
      characteristics: trimToNull(value.characteristics),
      moreInfo: trimToNull(value.moreInfo),
    }),
  );

export function toDifficultyRequestPayload(
  values: DifficultyFormParsedValues,
): DifficultyRequestPayload {
  return {
    name: values.name,
    type: values.type,
    description: values.description,
    characteristics: trimToNull(values.characteristics),
    moreInfo: trimToNull(values.moreInfo),
  };
}
