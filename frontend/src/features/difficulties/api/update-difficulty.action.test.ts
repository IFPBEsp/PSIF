import { revalidatePath } from "next/cache";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { sendDifficultyCommand } from "@/features/difficulties/api/difficulty-command";
import type { Difficulty } from "@/features/difficulties/types/difficulty.types";

import { updateDifficultyAction } from "./update-difficulty.action";

vi.mock("next/cache", () => ({ revalidatePath: vi.fn() }));
vi.mock("@/features/difficulties/api/difficulty-command", async () => {
  const actual = await vi.importActual<
    typeof import("@/features/difficulties/api/difficulty-command")
  >("@/features/difficulties/api/difficulty-command");
  return { ...actual, sendDifficultyCommand: vi.fn() };
});

const validId = "70000000-0000-0000-0000-000000000001";

const updatedDifficulty: Difficulty = {
  id: validId,
  name: "Dislexia atualizada",
  type: "LEARNING_DIFFICULTY",
  description: "Nova descrição.",
  characteristics: null,
  moreInfo: null,
  activeStudentCount: 1,
  status: "ACTIVE",
  createdAt: "2026-12-01T10:00:00Z",
  createdBy: { id: "u1", name: "Ana" },
  updatedAt: "2026-12-02T10:00:00Z",
  updatedBy: { id: "u1", name: "Ana" },
};

describe("updateDifficultyAction", () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it("updates difficulty and revalidates list path", async () => {
    vi.mocked(sendDifficultyCommand).mockResolvedValue(updatedDifficulty);

    const result = await updateDifficultyAction(validId, {
      name: "Dislexia atualizada",
      type: "LEARNING_DIFFICULTY",
      description: "Nova descrição.",
    });

    expect(result).toEqual({ ok: true, data: updatedDifficulty });
    expect(sendDifficultyCommand).toHaveBeenCalledWith(`/difficulties/${validId}`, {
      method: "PUT",
      body: JSON.stringify({
        name: "Dislexia atualizada",
        type: "LEARNING_DIFFICULTY",
        description: "Nova descrição.",
        characteristics: null,
        moreInfo: null,
      }),
    });
    expect(revalidatePath).toHaveBeenCalledWith("/difficulties");
  });

  it("returns 404 for invalid id without calling backend", async () => {
    const result = await updateDifficultyAction("invalid-id", {
      name: "Dislexia",
      type: "LEARNING_DIFFICULTY",
      description: "Desc",
    });

    expect(result).toMatchObject({ ok: false, error: { status: 404 } });
    expect(sendDifficultyCommand).not.toHaveBeenCalled();
  });

  it("returns 400 for invalid payload", async () => {
    const result = await updateDifficultyAction(validId, {
      name: "",
      type: "UNKNOWN",
      description: "",
    });

    expect(result).toMatchObject({ ok: false, error: { status: 400 } });
    expect(sendDifficultyCommand).not.toHaveBeenCalled();
  });
});
