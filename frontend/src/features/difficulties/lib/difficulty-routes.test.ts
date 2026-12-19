import { describe, expect, it } from "vitest";

import {
  DIFFICULTIES_PATH,
  editDifficultyPath,
  safeDifficultyListHref,
  withDifficultyNotice,
  withDifficultyReturn,
} from "./difficulty-routes";

describe("difficulty routes", () => {
  it("preserves safe list return params and rejects external URLs", () => {
    const filteredList = "/difficulties?type=DISORDER&status=TODOS";
    expect(safeDifficultyListHref(filteredList)).toBe(filteredList);
    expect(safeDifficultyListHref("https://evil.example")).toBe(DIFFICULTIES_PATH);
    expect(safeDifficultyListHref("/students")).toBe(DIFFICULTIES_PATH);

    expect(withDifficultyReturn(editDifficultyPath("1"), filteredList)).toBe(
      "/difficulties/1/edit?returnTo=%2Fdifficulties%3Ftype%3DDISORDER%26status%3DTODOS",
    );
    expect(withDifficultyReturn(editDifficultyPath("1"), DIFFICULTIES_PATH)).toBe(
      "/difficulties/1/edit",
    );
  });

  it("appends notice query parameter preserving existing filters", () => {
    expect(withDifficultyNotice("/difficulties?status=INATIVOS", "updated")).toBe(
      "/difficulties?status=INATIVOS&notice=updated",
    );
    expect(withDifficultyNotice("/difficulties", "created")).toBe(
      "/difficulties?notice=created",
    );
  });
});
