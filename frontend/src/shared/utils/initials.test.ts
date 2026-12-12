import { describe, expect, it } from "vitest";

import { initialsFromName } from "./initials";

describe("initialsFromName", () => {
  it("uses the first letters of the first and last names", () => {
    expect(initialsFromName("Ana Paula de Souza")).toBe("AS");
    expect(initialsFromName("joão silva")).toBe("JS");
  });

  it("uses one letter for a single name", () => {
    expect(initialsFromName("Ana")).toBe("A");
  });

  it("never returns an empty circle", () => {
    expect(initialsFromName("  ")).toBe("?");
  });
});
