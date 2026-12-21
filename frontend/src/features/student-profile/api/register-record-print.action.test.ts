import { cookies } from "next/headers";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";

import { registerRecordPrintAction } from "./register-record-print.action";

vi.mock("next/headers", () => ({ cookies: vi.fn() }));

vi.mock("@/shared/lib/api/authenticated-fetch", () => ({ authenticatedFetch: vi.fn() }));

const STUDENT_ID = "50000000-0000-0000-0000-000000000001";
const PRINTED_AT = "2026-03-10T12:00:00Z";
const setCookie = vi.fn();

describe("registerRecordPrintAction", () => {
  beforeEach(() => {
    const values: Record<string, string> = {
      psif_access_token: "acesso",
      psif_refresh_token: "renovacao",
    };
    vi.mocked(cookies).mockResolvedValue({
      get: (name: string) => (values[name] ? { value: values[name] } : undefined),
      set: setCookie,
    } as unknown as Awaited<ReturnType<typeof cookies>>);
  });

  afterEach(() => {
    vi.resetAllMocks();
  });

  it("registers the print and returns its date", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({ data: { printedAt: PRINTED_AT } });

    expect(await registerRecordPrintAction(STUDENT_ID)).toEqual({
      ok: true,
      data: { printedAt: PRINTED_AT },
    });
    expect(authenticatedFetch).toHaveBeenCalledWith(`/students/${STUDENT_ID}/record-prints`, {
      method: "POST",
      accessToken: "acesso",
      refreshToken: "renovacao",
      cache: "no-store",
    });
  });

  it("stores the session renewed during the call", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({
      data: { printedAt: PRINTED_AT },
      tokens: { accessToken: "novo" },
    });

    await registerRecordPrintAction(STUDENT_ID);

    expect(setCookie).toHaveBeenCalledWith("psif_access_token", "novo", expect.anything());
  });

  it("rejects a malformed id without calling the backend", async () => {
    for (const id of ["7", undefined, { id: STUDENT_ID }]) {
      expect(await registerRecordPrintAction(id)).toMatchObject({
        ok: false,
        error: { status: 404 },
      });
    }

    expect(authenticatedFetch).not.toHaveBeenCalled();
  });

  it("returns the backend failure", async () => {
    const error = { type: "about:blank", title: "Acesso negado", status: 403, detail: "Negado" };
    vi.mocked(authenticatedFetch).mockRejectedValue(error);

    expect(await registerRecordPrintAction(STUDENT_ID)).toEqual({ ok: false, error });
  });
});
