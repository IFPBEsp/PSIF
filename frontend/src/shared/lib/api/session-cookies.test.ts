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

  it("uses the validity returned by the backend", () => {
    const [access, refresh] = sessionCookies({
      accessToken: "a",
      refreshToken: "r",
      expiresInSeconds: 120,
      refreshExpiresInSeconds: 900,
    });

    expect(access?.options.maxAge).toBe(120);
    expect(refresh?.options.maxAge).toBe(900);
  });

  it("keeps the current refresh cookie when the renewal only returns an access token", () => {
    const cookies = sessionCookies({ accessToken: "a" });

    expect(cookies.map((cookie) => cookie.name)).toEqual(["psif_access_token"]);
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

  it("rejects responses without an access token", () => {
    expect(() => toSessionTokens({ refreshToken: "r" })).toThrow("tokens da sessão");
  });

  it("carries the token validity returned by the backend", () => {
    expect(
      toSessionTokens({
        accessToken: "a",
        refreshToken: "r",
        expiresInSeconds: 600,
        refreshExpiresInSeconds: 7200,
      }),
    ).toEqual({
      accessToken: "a",
      refreshToken: "r",
      expiresInSeconds: 600,
      refreshExpiresInSeconds: 7200,
    });
  });

  it("accepts a renewal that only returns the access token", () => {
    expect(toSessionTokens({ accessToken: "a" })).toEqual({ accessToken: "a" });
  });
});
