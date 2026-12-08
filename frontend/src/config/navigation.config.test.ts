import { describe, expect, it } from "vitest";

import { navigationItems } from "./navigation.config";

describe("navigation permissions", () => {
  it("uses the permission catalog for the student list and profile", () => {
    expect(navigationItems.find((item) => item.href === "/students")?.permission).toBe("STUDENTS_LIST");
    expect(navigationItems.find((item) => item.href === "/profile")?.permission).toBe("STUDENTS_VIEW");
  });

  it("keeps universal routes independent of permission identifiers", () => {
    expect(navigationItems.find((item) => item.href === "/schedule")?.permission).toBeUndefined();
  });
});
