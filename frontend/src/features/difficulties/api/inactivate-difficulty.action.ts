"use server";

import { revalidatePath } from "next/cache";

import {
  DIFFICULTY_NOT_FOUND_ERROR,
  sendDifficultyCommand,
} from "@/features/difficulties/api/difficulty-command";
import { isDifficultyId } from "@/features/difficulties/lib/difficulty-id";
import { buildInactivateDifficultyUrl } from "@/features/difficulties/lib/difficulty-list-params";
import { DIFFICULTIES_PATH } from "@/features/difficulties/lib/difficulty-routes";
import type { Difficulty } from "@/features/difficulties/types/difficulty.types";
import { runAction, type ActionResult } from "@/shared/lib/api/action-result";

export async function inactivateDifficultyAction(id: string): Promise<ActionResult<Difficulty>> {
  return runAction(async () => {
    if (!isDifficultyId(id)) {
      throw DIFFICULTY_NOT_FOUND_ERROR;
    }

    const updated = await sendDifficultyCommand<Difficulty>(buildInactivateDifficultyUrl(id), {
      method: "POST",
    });

    revalidatePath(DIFFICULTIES_PATH);
    return updated;
  });
}
