import { describe, expect, it } from "vitest";

import { isDifficultyId } from "./difficulty-id";

describe("isDifficultyId", () => {
  it("accepts UUID values", () => {
    expect(isDifficultyId("70000000-0000-0000-0000-000000000001")).toBe(true);
  });

  it("rejects non-UUID values", () => {
    expect(isDifficultyId("not-a-uuid")).toBe(false);
    expect(isDifficultyId("")).toBe(false);
  });
});
