import { describe, expect, it } from "vitest";

import { isCourseId } from "./course-id";

describe("isCourseId", () => {
  it("accepts seed and random identifiers", () => {
    expect(isCourseId("10000000-0000-0000-0000-000000000001")).toBe(true);
    expect(isCourseId("3f2b8c1e-9a4d-4e2f-8b1a-2c3d4e5f6a7b")).toBe(true);
  });

  it("refuses anything that is not an identifier", () => {
    expect(isCourseId("new")).toBe(false);
    expect(isCourseId("../users")).toBe(false);
    expect(isCourseId(undefined)).toBe(false);
  });
});
