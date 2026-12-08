import { afterEach, describe, expect, it, vi } from "vitest";

import {
  accessCookieName,
  clearedSessionCookies,
  clearedSessionHintCookie,
  hadSession,
  readSessionTokens,
  refreshCookieName,
  sessionCookies,
  sessionHintCookieName,
  toSessionTokens,
} from "./session-cookies";

function cookieStore(values: Record<string, string>) {
  return { get: (name: string) => (name in values ? { value: values[name] ?? "" } : undefined) };
}

describe("session-cookies", () => {
  afterEach(() => {
    vi.unstubAllEnvs();
  });

  it("uses the default cookie names", () => {
    expect(accessCookieName()).toBe("psif_access_token");
    expect(refreshCookieName()).toBe("psif_refresh_token");
    expect(sessionHintCookieName()).toBe("psif_session_hint");
  });

  it("uses the configured cookie names", () => {
    vi.stubEnv("AUTH_ACCESS_COOKIE_NAME", "acesso");
    vi.stubEnv("AUTH_REFRESH_COOKIE_NAME", "renovacao");
    vi.stubEnv("AUTH_SESSION_HINT_COOKIE_NAME", "teve_sessao");

    expect(accessCookieName()).toBe("acesso");
    expect(refreshCookieName()).toBe("renovacao");
    expect(sessionHintCookieName()).toBe("teve_sessao");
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

    expect(cookies.map((cookie) => cookie.name)).toEqual([
      "psif_access_token",
      "psif_session_hint",
    ]);
  });

  it("marks that the browser had a session until the user logs out", () => {
    const hint = sessionCookies({ accessToken: "a" }).find(
      (cookie) => cookie.name === "psif_session_hint",
    );

    expect(hint?.options.httpOnly).toBe(true);
    expect(hadSession(cookieStore({ psif_session_hint: hint?.value ?? "" }))).toBe(true);
    expect(hadSession(cookieStore({}))).toBe(false);
    expect(clearedSessionHintCookie().options.maxAge).toBe(0);
  });

  it("keeps the session hint when the session cookies are cleared", () => {
    expect(clearedSessionCookies().map((cookie) => cookie.name)).not.toContain("psif_session_hint");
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
