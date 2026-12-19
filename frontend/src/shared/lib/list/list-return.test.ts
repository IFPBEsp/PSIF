import { describe, expect, it } from "vitest";

import { resolveListReturn, withListReturn } from "./list-return";

const LIST = "/items";

describe("resolveListReturn", () => {
  it("keeps the list address with its filters", () => {
    expect(resolveListReturn("/items?search=tec&status=TODOS&page=1", LIST)).toBe(
      "/items?search=tec&status=TODOS&page=1",
    );
  });

  it("accepts the list without filters", () => {
    expect(resolveListReturn("/items", LIST)).toBe("/items");
  });

  it("falls back to the list when there is no return address", () => {
    expect(resolveListReturn(undefined, LIST)).toBe(LIST);
    expect(resolveListReturn(null, LIST)).toBe(LIST);
    expect(resolveListReturn("", LIST)).toBe(LIST);
  });

  it("refuses external addresses", () => {
    expect(resolveListReturn("https://example.com/items", LIST)).toBe(LIST);
    expect(resolveListReturn("//example.com/items", LIST)).toBe(LIST);
  });

  it("refuses other screens and the form itself", () => {
    expect(resolveListReturn("/other?search=tec", LIST)).toBe(LIST);
    expect(resolveListReturn("/items/new", LIST)).toBe(LIST);
    expect(resolveListReturn("/items/1/edit?search=tec", LIST)).toBe(LIST);
    expect(resolveListReturn("/items-archive", LIST)).toBe(LIST);
  });
});

describe("withListReturn", () => {
  it("adds the encoded list address to the form link", () => {
    expect(withListReturn("/items/new", "/items?search=tec&page=1")).toBe(
      "/items/new?returnTo=%2Fitems%3Fsearch%3Dtec%26page%3D1",
    );
  });

  it("round-trips through resolveListReturn", () => {
    const href = withListReturn("/items/new", "/items?search=t%C3%A9c");
    const returnTo = new URL(href, "http://x").searchParams.get("returnTo");

    expect(resolveListReturn(returnTo, LIST)).toBe("/items?search=t%C3%A9c");
  });
});
