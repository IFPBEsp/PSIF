import { describe, expect, it } from "vitest";

import {
  ACCESS_DENIED_MESSAGE,
  NOT_FOUND_MESSAGE,
  SESSION_ENDED_MESSAGE,
  UNEXPECTED_MESSAGE,
  describeSubmitError,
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
