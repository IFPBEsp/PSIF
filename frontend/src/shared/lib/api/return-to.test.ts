import { describe, expect, it } from "vitest";

import { buildReturnTo, safeReturnTo } from "./return-to";

describe("buildReturnTo", () => {
  it("keeps the filters of the requested screen", () => {
    expect(buildReturnTo("/alunos", "?page=2&sort=name,asc")).toBe(
      "/alunos?page=2&sort=name%2Casc",
    );
  });

  it("returns only the pathname without a query", () => {
    expect(buildReturnTo("/alunos", "")).toBe("/alunos");
  });

  it("drops the internal RSC parameter", () => {
    expect(buildReturnTo("/alunos", "?_rsc=abc")).toBe("/alunos");
    expect(buildReturnTo("/alunos", "?q=a&_rsc=abc")).toBe("/alunos?q=a");
  });
});

describe("safeReturnTo", () => {
  it("accepts a path of the application with its query", () => {
    expect(safeReturnTo("/students?page=2")).toBe("/students?page=2");
    expect(safeReturnTo("/")).toBe("/");
  });

  it("normalizes the path inside the application", () => {
    expect(safeReturnTo("/students/../agenda")).toBe("/agenda");
  });

  it("rejects values that are not a path of the application", () => {
    expect(safeReturnTo(undefined)).toBeNull();
    expect(safeReturnTo(42)).toBeNull();
    expect(safeReturnTo("")).toBeNull();
    expect(safeReturnTo("students")).toBeNull();
    expect(safeReturnTo("https://evil.com")).toBeNull();
    expect(safeReturnTo("//evil.com")).toBeNull();
    expect(safeReturnTo("/\\evil.com")).toBeNull();
    expect(safeReturnTo("/\\/evil.com")).toBeNull();
  });

  it("rejects control characters that browsers strip from the URL", () => {
    expect(safeReturnTo("/\t/evil.com")).toBeNull();
    expect(safeReturnTo("/\n/evil.com")).toBeNull();
    expect(safeReturnTo("/\r/evil.com")).toBeNull();
    expect(safeReturnTo("/\u0000/evil.com")).toBeNull();
    expect(safeReturnTo(decodeURIComponent("/%09/evil.com"))).toBeNull();
  });
});
