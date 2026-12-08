import { describe, expect, it } from "vitest";

import { normalizeSearchTerm } from "./search-term";

describe("normalizeSearchTerm", () => {
  it("ignores terms shorter than 2 characters", () => {
    expect(normalizeSearchTerm("a")).toBeNull();
    expect(normalizeSearchTerm("  a ")).toBeNull();
    expect(normalizeSearchTerm(null)).toBeNull();
  });

  it("keeps trimmed terms with 2 or more characters", () => {
    expect(normalizeSearchTerm(" in ")).toBe("in");
  });
});
