import { notFound, redirect } from "next/navigation";
import { describe, expect, it } from "vitest";

import { isApiError, runAction } from "./action-result";
import { SESSION_ENDED_TYPE, sessionStateFromError } from "./session-state";

describe("runAction", () => {
  it("wraps successful results", async () => {
    await expect(runAction(async () => 42)).resolves.toEqual({ ok: true, data: 42 });
  });

  it("returns ApiError failures", async () => {
    const error = { type: "about:blank", title: "Conflito", status: 409, detail: "Já existe." };

    await expect(
      runAction(async () => {
        throw error;
      }),
    ).resolves.toEqual({ ok: false, error });
  });

  it("keeps the problem type of session errors", async () => {
    const error = {
      type: SESSION_ENDED_TYPE,
      title: "Sessão encerrada",
      status: 401,
      detail: "Sessão encerrada",
    };

    const result = await runAction(async () => {
      throw error;
    });

    expect(result).toEqual({ ok: false, error });
    expect(result.ok ? null : sessionStateFromError(result.error)).toBe("session-ended");
  });

  it("hides unknown failures behind a generic error", async () => {
    const result = await runAction(async () => {
      throw new Error("stack trace");
    });

    expect(result).toEqual({
      ok: false,
      error: expect.objectContaining({ status: 500, title: "Erro inesperado" }),
    });
  });

  it("lets Next.js navigation errors bubble up", async () => {
    await expect(runAction(async () => redirect("/login"))).rejects.toMatchObject({
      digest: expect.stringContaining("NEXT_REDIRECT"),
    });
    await expect(runAction(async () => notFound())).rejects.toMatchObject({
      digest: expect.stringContaining("NEXT_HTTP_ERROR_FALLBACK;404"),
    });
  });
});

describe("isApiError", () => {
  it("recognizes mapped errors", () => {
    expect(isApiError({ type: "x", title: "t", status: 400, detail: "d" })).toBe(true);
    expect(isApiError(new Error("x"))).toBe(false);
  });
});
