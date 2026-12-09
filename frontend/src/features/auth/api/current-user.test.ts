import { cookies, headers } from "next/headers";
import { afterEach, describe, expect, it, vi } from "vitest";

import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";

import { getCurrentReturnTo, getCurrentSession } from "./current-user";

vi.mock("next/headers", () => ({ cookies: vi.fn(), headers: vi.fn() }));

vi.mock("@/shared/lib/api/authenticated-fetch", () => ({ authenticatedFetch: vi.fn() }));

const identity = {
  id: "maria",
  name: "Maria",
  email: "maria@email.com",
  role: "GUARDIAN",
  status: "ACTIVE",
  permissions: ["STUDENTS_VIEW"],
};

function withCookies(values: Record<string, string>) {
  vi.mocked(cookies).mockResolvedValue({
    get: (name: string) => (values[name] ? { value: values[name] } : undefined),
  } as unknown as Awaited<ReturnType<typeof cookies>>);
}

function withHeaders(values: Record<string, string>) {
  vi.mocked(headers).mockResolvedValue(new Headers(values) as Awaited<ReturnType<typeof headers>>);
}

describe("getCurrentSession", () => {
  afterEach(() => {
    vi.resetAllMocks();
  });

  it("is unauthenticated without tokens and without the session hint", async () => {
    withHeaders({});
    withCookies({});

    expect(await getCurrentSession()).toEqual({ status: "unauthenticated" });
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });

  it("ends the session when the browser had a session before", async () => {
    withHeaders({});
    withCookies({ psif_session_hint: "1" });

    expect(await getCurrentSession()).toEqual({ status: "session-ended" });
  });

  it("ends the session when only the refresh token is left", async () => {
    withHeaders({});
    withCookies({ psif_refresh_token: "r" });

    expect(await getCurrentSession()).toEqual({ status: "session-ended" });
  });

  it("follows the state forced by the proxy", async () => {
    withCookies({ psif_access_token: "acesso" });

    withHeaders({ "x-psif-session-state": "access-disabled" });
    expect(await getCurrentSession()).toEqual({ status: "access-disabled" });

    withHeaders({ "x-psif-session-state": "session-ended" });
    expect(await getCurrentSession()).toEqual({ status: "session-ended" });

    expect(authenticatedFetch).not.toHaveBeenCalled();
  });

  it("returns the authenticated user from /auth/me", async () => {
    withHeaders({});
    withCookies({ psif_access_token: "acesso" });
    vi.mocked(authenticatedFetch).mockResolvedValue({ data: identity });

    expect(await getCurrentSession()).toEqual({
      status: "authenticated",
      user: { ...identity, jobTitle: undefined },
    });
    expect(authenticatedFetch).toHaveBeenCalledWith(
      "/auth/me",
      expect.objectContaining({ accessToken: "acesso" }),
    );
  });

  it("shows the disabled account answered by /auth/me", async () => {
    withHeaders({});
    withCookies({ psif_access_token: "acesso" });
    vi.mocked(authenticatedFetch).mockRejectedValue({
      type: "urn:psif:auth:account-disabled",
      status: 401,
    });

    expect(await getCurrentSession()).toEqual({ status: "access-disabled" });
  });

  it("ends the session answered by /auth/me", async () => {
    withHeaders({});
    withCookies({ psif_access_token: "acesso" });
    vi.mocked(authenticatedFetch).mockRejectedValue({
      type: "urn:psif:auth:session-ended",
      status: 401,
    });

    expect(await getCurrentSession()).toEqual({ status: "session-ended" });
  });

  it("ends the session on a generic 401", async () => {
    withHeaders({});
    withCookies({ psif_access_token: "acesso" });
    vi.mocked(authenticatedFetch).mockRejectedValue({ type: "about:blank", status: 401 });

    expect(await getCurrentSession()).toEqual({ status: "session-ended" });
  });

  it("propagates other failures to the error boundary", async () => {
    withHeaders({});
    withCookies({ psif_access_token: "acesso" });
    const failure = { type: "about:blank", status: 503 };
    vi.mocked(authenticatedFetch).mockRejectedValue(failure);

    await expect(getCurrentSession()).rejects.toBe(failure);
  });
});

describe("getCurrentReturnTo", () => {
  afterEach(() => {
    vi.resetAllMocks();
  });

  it("uses the return path forwarded by the proxy", async () => {
    withHeaders({ "x-psif-return-to": "/students?page=2", "x-psif-pathname": "/students" });

    expect(await getCurrentReturnTo()).toBe("/students?page=2");
  });

  it("falls back to the pathname and then to the root", async () => {
    withHeaders({ "x-psif-pathname": "/students" });
    expect(await getCurrentReturnTo()).toBe("/students");

    withHeaders({});
    expect(await getCurrentReturnTo()).toBe("/");
  });
});
