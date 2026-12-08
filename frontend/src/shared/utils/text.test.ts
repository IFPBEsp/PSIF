import { describe, expect, it } from "vitest";

import { includesText, normalizeText } from "./text";

describe("text", () => {
  it("removes accents and case", () => {
    expect(normalizeText("  Informática ")).toBe("informatica");
  });

  it("matches ignoring accents and case", () => {
    expect(includesText("Técnico em Informática", "INFO")).toBe(true);
    expect(includesText("Matemática", "port")).toBe(false);
  });
});
