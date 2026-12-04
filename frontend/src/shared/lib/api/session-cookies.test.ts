import { afterEach, describe, expect, it, vi } from "vitest";

import {
  accessCookieName,
  clearedSessionCookies,
  readSessionTokens,
  refreshCookieName,
  sessionCookies,
  toSessionTokens,
} from "./session-cookies";

describe("session-cookies", () => {
  afterEach(() => {
    vi.unstubAllEnvs();
  });

  it("uses the default cookie names", () => {
    expect(accessCookieName()).toBe("psif_access_token");
    expect(refreshCookieName()).toBe("psif_refresh_token");
  });

  it("uses the configured cookie names", () => {
    vi.stubEnv("AUTH_ACCESS_COOKIE_NAME", "acesso");
    vi.stubEnv("AUTH_REFRESH_COOKIE_NAME", "renovacao");

    expect(accessCookieName()).toBe("acesso");
    expect(refreshCookieName()).toBe("renovacao");
  });

  it("writes httpOnly cookies without secure outside production", () => {
    const [access, refresh] = sessionCookies({ accessToken: "a", refreshToken: "r" });

    expect(access).toMatchObject({
      name: "psif_access_token",
      value: "a",
      options: { httpOnly: true, secure: false, sameSite: "lax", path: "/" },
    });
    expect(refresh?.options.maxAge).toBe(7200);
    expect(access?.options.maxAge).toBe(600);
  });

  it("marks the cookies as secure in production", () => {
    vi.stubEnv("NODE_ENV", "production");

    const [access] = sessionCookies({ accessToken: "a", refreshToken: "r" });

    expect(access?.options.secure).toBe(true);
  });

  it("clears the cookies with maxAge zero", () => {
    const cookies = clearedSessionCookies();

    expect(cookies).toHaveLength(2);
    expect(cookies.every((cookie) => cookie.value === "" && cookie.options.maxAge === 0)).toBe(
      true,
    );
  });

  it("reads the tokens from a cookie store", () => {
    const values = new Map([
      ["psif_access_token", "a"],
      ["psif_refresh_token", "r"],
    ]);

    const tokens = readSessionTokens({ get: (name) => ({ value: values.get(name) ?? "" }) });

    expect(tokens).toEqual({ accessToken: "a", refreshToken: "r" });
  });

  it("returns undefined for absent tokens", () => {
    expect(readSessionTokens({ get: () => undefined })).toEqual({
      accessToken: undefined,
      refreshToken: undefined,
    });
  });

  it("rejects incomplete backend responses", () => {
    expect(() => toSessionTokens({ accessToken: "a" })).toThrow("tokens da sessão");
  });
});
