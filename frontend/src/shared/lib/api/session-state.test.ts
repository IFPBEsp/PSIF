import { describe, expect, it } from "vitest";

import {
  ACCESS_DISABLED_TYPE,
  FIRST_ACCESS_REQUIRED_TYPE,
  SESSION_ENDED_TYPE,
  isSessionStateError,
  sessionStateFromError,
} from "./session-state";

describe("sessionStateFromError", () => {
  it("maps the session ended type", () => {
    expect(sessionStateFromError({ type: SESSION_ENDED_TYPE, status: 401 })).toBe("session-ended");
  });

  it("maps the access disabled type", () => {
    expect(sessionStateFromError({ type: ACCESS_DISABLED_TYPE, status: 401 })).toBe(
      "access-disabled",
    );
  });

  it("maps the first access type", () => {
    expect(sessionStateFromError({ type: FIRST_ACCESS_REQUIRED_TYPE, status: 403 })).toBe(
      "first-access-required",
    );
  });

  it("ignores unrelated errors", () => {
    expect(sessionStateFromError({ type: "about:blank", status: 401 })).toBeNull();
    expect(sessionStateFromError(new Error("falha"))).toBeNull();
    expect(sessionStateFromError(null)).toBeNull();
  });

  it("reports whether the error represents a session state", () => {
    expect(isSessionStateError({ type: SESSION_ENDED_TYPE, status: 401 })).toBe(true);
    expect(isSessionStateError({ type: "about:blank", status: 500 })).toBe(false);
  });
});
