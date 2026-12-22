import { describe, expect, it } from "vitest";

import { DIFFICULTIES_PATH, NEW_DIFFICULTY_PATH, editDifficultyPath } from "./difficulty-routes";

describe("difficulty routes", () => {
  it("builds the list, new and edit routes", () => {
    expect(DIFFICULTIES_PATH).toBe("/difficulties");
    expect(NEW_DIFFICULTY_PATH).toBe("/difficulties/new");
    expect(editDifficultyPath("10000000-0000-0000-0000-000000000001")).toBe(
      "/difficulties/10000000-0000-0000-0000-000000000001/edit",
    );
  });
});
