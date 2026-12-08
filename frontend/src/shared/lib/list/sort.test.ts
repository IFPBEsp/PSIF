import { describe, expect, it } from "vitest";

import { nextSort, parseSort, serializeSort, toAriaSort } from "./sort";

describe("sort", () => {
  it("parses field and direction", () => {
    expect(parseSort("code,asc")).toEqual({ key: "code", direction: "asc" });
    expect(parseSort("code,up")).toBeNull();
    expect(parseSort(null)).toBeNull();
  });

  it("serializes in the backend format", () => {
    expect(serializeSort({ key: "name", direction: "desc" })).toBe("name,desc");
  });

  it("toggles direction on the same column and resets on another", () => {
    expect(nextSort(null, "name")).toEqual({ key: "name", direction: "asc" });
    expect(nextSort({ key: "name", direction: "asc" }, "name")).toEqual({
      key: "name",
      direction: "desc",
    });
    expect(nextSort({ key: "name", direction: "desc" }, "name")).toEqual({
      key: "name",
      direction: "asc",
    });
    expect(nextSort({ key: "name", direction: "desc" }, "code")).toEqual({
      key: "code",
      direction: "asc",
    });
  });

  it("maps to aria-sort", () => {
    expect(toAriaSort({ key: "name", direction: "asc" }, "name")).toBe("ascending");
    expect(toAriaSort({ key: "name", direction: "desc" }, "name")).toBe("descending");
    expect(toAriaSort({ key: "name", direction: "asc" }, "code")).toBe("none");
  });
});
