import { describe, expect, it } from "vitest";

import { generateTemporaryPassword, isValidTemporaryPassword } from "./temporary-password";

describe("temporary password", () => {
  it("requires 8 characters with letters and numbers", () => {
    expect(isValidTemporaryPassword("abc12345")).toBe(true);
    expect(isValidTemporaryPassword("abc1234")).toBe(false);
    expect(isValidTemporaryPassword("abcdefgh")).toBe(false);
    expect(isValidTemporaryPassword("12345678")).toBe(false);
  });

  it("generates valid passwords", () => {
    for (let attempt = 0; attempt < 50; attempt += 1) {
      const password = generateTemporaryPassword();

      expect(password).toHaveLength(10);
      expect(isValidTemporaryPassword(password)).toBe(true);
    }
  });

  it("never generates passwords shorter than the minimum", () => {
    expect(generateTemporaryPassword(4)).toHaveLength(8);
  });
});
