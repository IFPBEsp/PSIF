import { revalidatePath } from "next/cache";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { sendDifficultyCommand } from "@/features/difficulties/api/difficulty-command";

import { reactivateDifficultyAction } from "./reactivate-difficulty.action";

vi.mock("next/cache", () => ({ revalidatePath: vi.fn() }));
vi.mock("@/features/difficulties/api/difficulty-command", async () => {
  const actual = await vi.importActual<
    typeof import("@/features/difficulties/api/difficulty-command")
  >("@/features/difficulties/api/difficulty-command");
  return { ...actual, sendDifficultyCommand: vi.fn() };
});

const validId = "70000000-0000-0000-0000-000000000001";

describe("reactivateDifficultyAction", () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it("posts to reactivate endpoint and revalidates list", async () => {
    vi.mocked(sendDifficultyCommand).mockResolvedValue({ id: validId, status: "ACTIVE" });

    const result = await reactivateDifficultyAction(validId);

    expect(result).toEqual({ ok: true, data: { id: validId, status: "ACTIVE" } });
    expect(sendDifficultyCommand).toHaveBeenCalledWith(`/difficulties/${validId}/reactivate`, {
      method: "POST",
    });
    expect(revalidatePath).toHaveBeenCalledWith("/difficulties");
  });

  it("returns 404 for invalid id", async () => {
    const result = await reactivateDifficultyAction("invalid");

    expect(result).toMatchObject({ ok: false, error: { status: 404 } });
    expect(sendDifficultyCommand).not.toHaveBeenCalled();
  });
});
