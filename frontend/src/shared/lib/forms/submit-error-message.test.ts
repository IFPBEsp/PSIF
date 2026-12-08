import { describe, expect, it } from "vitest";

import {
  ACCESS_DENIED_MESSAGE,
  NOT_FOUND_MESSAGE,
  SESSION_ENDED_MESSAGE,
  OFFLINE_MESSAGE,
  UNEXPECTED_MESSAGE,
  describeFailure,
  describeSubmitError,
  isNetworkError,
  isSystemError,
} from "./submit-error-message";

describe("describeSubmitError", () => {
  it("keeps business messages from the backend", () => {
    expect(
      describeSubmitError({
        type: "about:blank",
        title: "Conflito",
        status: 409,
        detail: "Já existe.",
      }),
    ).toBe("Já existe.");
  });

  it("hides server failures behind the unexpected error message", () => {
    expect(
      describeSubmitError({
        type: "about:blank",
        title: "Erro inesperado",
        status: 500,
        detail: "NullPointerException",
      }),
    ).toBe(UNEXPECTED_MESSAGE);
  });

  it.each([
    [401, SESSION_ENDED_MESSAGE],
    [403, ACCESS_DENIED_MESSAGE],
    [404, NOT_FOUND_MESSAGE],
  ])("uses the system message for status %i", (status, message) => {
    expect(
      describeSubmitError({
        type: "about:blank",
        title: "Erro",
        status,
        detail: "Full authentication is required to access this resource",
      }),
    ).toBe(message);
  });
});

describe("describeFailure", () => {
  it("reports offline when the device has no connection", () => {
    expect(describeFailure(new Error("boom"), false)).toBe(OFFLINE_MESSAGE);
  });

  it("reports offline for a rejected fetch even when the browser says it is online", () => {
    expect(describeFailure(new TypeError("Failed to fetch"), true)).toBe(OFFLINE_MESSAGE);
  });

  it("reports an unexpected error otherwise", () => {
    expect(describeFailure(new Error("boom"), true)).toBe(UNEXPECTED_MESSAGE);
  });

  it("only treats TypeError network failures as network errors", () => {
    expect(isNetworkError(new TypeError("Load failed"))).toBe(true);
    expect(isNetworkError(new Error("Failed to fetch"))).toBe(false);
    expect(isNetworkError(new TypeError("x is undefined"))).toBe(false);
  });
});

describe("isSystemError", () => {
  it("treats server failures as system errors", () => {
    expect(isSystemError({ type: "about:blank", title: "Erro", status: 500, detail: "x" })).toBe(
      true,
    );
    expect(isSystemError({ type: "about:blank", title: "Erro", status: 503, detail: "x" })).toBe(
      true,
    );
  });

  it("does not treat business and validation errors as system errors", () => {
    expect(isSystemError({ type: "about:blank", title: "Erro", status: 409, detail: "x" })).toBe(
      false,
    );
    expect(isSystemError({ type: "about:blank", title: "Erro", status: 422, detail: "x" })).toBe(
      false,
    );
  });
});
