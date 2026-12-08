import { describe, expect, it } from "vitest";

import { isDarkTheme } from "./theme";

describe("isDarkTheme", () => {
  it("follows the theme the user chose", () => {
    expect(isDarkTheme("dark", false)).toBe(true);
    expect(isDarkTheme("light", true)).toBe(false);
  });

  it("follows the system when the user chose the system theme or nothing", () => {
    expect(isDarkTheme("system", true)).toBe(true);
    expect(isDarkTheme("system", false)).toBe(false);
    expect(isDarkTheme(null, true)).toBe(true);
    expect(isDarkTheme(null, false)).toBe(false);
  });
});
