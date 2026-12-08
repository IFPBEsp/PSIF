import { describe, expect, it } from "vitest";

import { SESSION_ENDED_TYPE } from "@/shared/lib/api/session-state";

import { OFFLINE_MESSAGE, SESSION_ENDED_MESSAGE, UNEXPECTED_MESSAGE } from "./submit-error-message";
import { failureFromApiError, failureFromException, isFailedActionResult } from "./submit-failure";

const conflict = { type: "about:blank", title: "Conflito", status: 409, detail: "Já existe." };
const serverError = { type: "about:blank", title: "Erro", status: 503, detail: "Fora do ar." };
const sessionEnded = { type: SESSION_ENDED_TYPE, title: "Sessão", status: 401, detail: "Sessão." };

describe("failureFromApiError", () => {
  it("keeps the business message without retry", () => {
    expect(failureFromApiError(conflict)).toEqual({ message: "Já existe.", retryable: false });
  });

  it("uses the message left by the field mapping", () => {
    expect(failureFromApiError(conflict, "Nome repetido.")).toEqual({
      message: "Nome repetido.",
      retryable: false,
    });
  });

  it("offers retry only for system errors", () => {
    expect(failureFromApiError(serverError)).toEqual({
      message: UNEXPECTED_MESSAGE,
      retryable: true,
    });
  });

  it("does not offer retry when the session ended", () => {
    expect(failureFromApiError(sessionEnded)).toEqual({
      message: SESSION_ENDED_MESSAGE,
      retryable: false,
    });
  });
});

describe("failureFromException", () => {
  it("offers retry for connection failures", () => {
    expect(failureFromException(new TypeError("Failed to fetch"), true)).toEqual({
      message: OFFLINE_MESSAGE,
      retryable: true,
    });
  });

  it("offers retry for unexpected failures", () => {
    expect(failureFromException(new Error("falha"), true)).toEqual({
      message: UNEXPECTED_MESSAGE,
      retryable: true,
    });
  });

  it("describes thrown API errors like action results", () => {
    expect(failureFromException(conflict, true)).toEqual({
      message: "Já existe.",
      retryable: false,
    });
  });
});

describe("isFailedActionResult", () => {
  it("recognizes failed action results", () => {
    expect(isFailedActionResult({ ok: false, error: conflict })).toBe(true);
  });

  it("ignores other confirmation outcomes", () => {
    expect(isFailedActionResult({ ok: true, data: undefined })).toBe(false);
    expect(isFailedActionResult(false)).toBe(false);
    expect(isFailedActionResult(undefined)).toBe(false);
  });
});
