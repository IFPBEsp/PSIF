import { revalidatePath } from "next/cache";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { sendDifficultyCommand } from "@/features/difficulties/api/difficulty-command";
import type { Difficulty } from "@/features/difficulties/types/difficulty.types";

import { createDifficultyAction } from "./create-difficulty.action";

vi.mock("next/cache", () => ({ revalidatePath: vi.fn() }));
vi.mock("@/features/difficulties/api/difficulty-command", () => ({
  sendDifficultyCommand: vi.fn(),
}));

const createdDifficulty: Difficulty = {
  id: "70000000-0000-0000-0000-000000000001",
  name: "Dislexia",
  type: "LEARNING_DIFFICULTY",
  description: "Dificuldade na leitura.",
  characteristics: null,
  moreInfo: null,
  activeStudentCount: 0,
  status: "ACTIVE",
  createdAt: "2026-12-01T10:00:00Z",
  createdBy: { id: "u1", name: "Ana" },
  updatedAt: null,
  updatedBy: null,
};

describe("createDifficultyAction", () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it("posts validated payload and revalidates list path", async () => {
    vi.mocked(sendDifficultyCommand).mockResolvedValue(createdDifficulty);

    const result = await createDifficultyAction({
      name: "  Dislexia  ",
      type: "LEARNING_DIFFICULTY",
      description: "  Dificuldade na leitura.  ",
      characteristics: "   ",
      moreInfo: "",
    });

    expect(result).toEqual({ ok: true, data: createdDifficulty });
    expect(sendDifficultyCommand).toHaveBeenCalledWith("/difficulties", {
      method: "POST",
      body: JSON.stringify({
        name: "Dislexia",
        type: "LEARNING_DIFFICULTY",
        description: "Dificuldade na leitura.",
        characteristics: null,
        moreInfo: null,
      }),
    });
    expect(revalidatePath).toHaveBeenCalledWith("/difficulties");
  });

  it("returns 400 validation error without calling backend", async () => {
    const result = await createDifficultyAction({
      name: "",
      type: "LEARNING_DIFFICULTY",
      description: "",
    });

    expect(result).toMatchObject({ ok: false, error: { status: 400 } });
    expect(sendDifficultyCommand).not.toHaveBeenCalled();
  });
});
