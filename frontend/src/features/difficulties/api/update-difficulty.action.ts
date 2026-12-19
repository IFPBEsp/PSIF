"use server";

import { revalidatePath } from "next/cache";

import {
  DIFFICULTY_NOT_FOUND_ERROR,
  sendDifficultyCommand,
} from "@/features/difficulties/api/difficulty-command";
import { isDifficultyId } from "@/features/difficulties/lib/difficulty-id";
import { buildDifficultyUrl } from "@/features/difficulties/lib/difficulty-list-params";
import { DIFFICULTIES_PATH } from "@/features/difficulties/lib/difficulty-routes";
import { invalidInputError } from "@/features/difficulties/lib/invalid-input-error";
import { difficultyRequestSchema } from "@/features/difficulties/schemas/difficulty-form.schema";
import type { Difficulty } from "@/features/difficulties/types/difficulty.types";
import { runAction, type ActionResult } from "@/shared/lib/api/action-result";

export async function updateDifficultyAction(
  id: string,
  input: unknown,
): Promise<ActionResult<Difficulty>> {
  return runAction(async () => {
    if (!isDifficultyId(id)) {
      throw DIFFICULTY_NOT_FOUND_ERROR;
    }

    const parsed = difficultyRequestSchema.safeParse(input);

    if (!parsed.success) {
      throw invalidInputError(parsed.error);
    }

    const updated = await sendDifficultyCommand<Difficulty>(buildDifficultyUrl(id), {
      method: "PUT",
      body: JSON.stringify(parsed.data),
    });

    revalidatePath(DIFFICULTIES_PATH);
    return updated;
  });
}
