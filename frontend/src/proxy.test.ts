import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { refreshSession } from "@/shared/lib/api/refresh-token";

import { proxy } from "./proxy";

vi.mock("@/shared/lib/api/refresh-token", () => ({
  refreshSession: vi.fn(),
}));

describe("proxy", () => {
  afterEach(() => {
    vi.mocked(refreshSession).mockReset();
  });

  it("keeps the request untouched when the access token is valid", async () => {
    const response = await proxy(
      request("/", `psif_access_token=${token(3600)}; psif_refresh_token=r`),
    );

    expect(response.status).toBe(200);
    expect(response.cookies.get("psif_access_token")).toBeUndefined();
    expect(refreshSession).not.toHaveBeenCalled();
  });

  it("refreshes when the access token is missing", async () => {
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo", refreshToken: "novo-r" });

    const response = await proxy(request("/alunos", "psif_refresh_token=antigo"));

    expect(refreshSession).toHaveBeenCalledWith("antigo");
    expect(response.cookies.get("psif_access_token")?.value).toBe("novo");
    expect(response.cookies.get("psif_refresh_token")?.value).toBe("novo-r");
  });

  it("renews the chosen student together with the session", async () => {
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo", refreshToken: "novo-r" });

    const response = await proxy(
      request("/agenda", "psif_refresh_token=r; psif_selected_student=maria.aluno-ana"),
    );

    expect(response.cookies.get("psif_selected_student")).toMatchObject({
      value: "maria.aluno-ana",
      httpOnly: true,
    });
  });

  it("refreshes when the access token is expired", async () => {
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo", refreshToken: "novo-r" });

    const response = await proxy(
      request("/alunos", `psif_access_token=${token(-60)}; psif_refresh_token=r`),
    );

    expect(refreshSession).toHaveBeenCalledWith("r");
    expect(response.cookies.get("psif_access_token")?.value).toBe("novo");
  });

  it("keeps the refresh cookie when the renewal only returns an access token", async () => {
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo" });

    const response = await proxy(
      request("/alunos", `psif_access_token=${token(-60)}; psif_refresh_token=r`),
    );

    expect(response.cookies.get("psif_access_token")?.value).toBe("novo");
    expect(response.cookies.get("psif_refresh_token")).toBeUndefined();
  });

  it("keeps cookies when the refresh token is rejected", async () => {
    vi.mocked(refreshSession).mockRejectedValue({
      type: "urn:psif:auth:session-ended",
      status: 401,
    });

    const response = await proxy(
      request("/alunos", `psif_access_token=${token(-60)}; psif_refresh_token=r`),
    );

    expect(response.cookies.get("psif_access_token")).toBeUndefined();
    expect(response.cookies.get("psif_refresh_token")).toBeUndefined();
  });

  it("clears the session cookies when the access was disabled", async () => {
    vi.mocked(refreshSession).mockRejectedValue({
      type: "urn:psif:auth:account-disabled",
      status: 403,
    });

    const response = await proxy(
      request("/alunos", `psif_access_token=${token(-60)}; psif_refresh_token=r`),
    );

    expect(response.cookies.get("psif_access_token")).toMatchObject({ value: "", maxAge: 0 });
    expect(response.cookies.get("psif_refresh_token")).toMatchObject({ value: "", maxAge: 0 });
    expect(forwardedHeader(response, "x-psif-session-state")).toBe("access-disabled");
    expect(forwardedHeader(response, "cookie")).not.toContain("psif_refresh_token");
  });

  it("forwards the requested path with the query string for the return after login", async () => {
    const response = await proxy(request("/alunos?page=2&_rsc=x", "psif_refresh_token=r"));

    expect(forwardedHeader(response, "x-psif-return-to")).toBe("/alunos?page=2");
    expect(forwardedHeader(response, "x-psif-pathname")).toBe("/alunos");
  });

  it("drops the session state header sent by the client", async () => {
    const forged = new NextRequest("http://localhost/", {
      headers: {
        cookie: `psif_access_token=${token(3600)}; psif_refresh_token=r`,
        "x-psif-session-state": "access-disabled",
      },
    });

    const response = await proxy(forged);

    expect(forwardedHeader(response, "x-psif-session-state")).toBeNull();
    expect(response.headers.get("x-middleware-override-headers")).not.toContain(
      "x-psif-session-state",
    );
  });

  it("keeps the cookies when the backend is unavailable", async () => {
    vi.mocked(refreshSession).mockRejectedValue({ type: "about:blank", status: 504 });

    const response = await proxy(request("/alunos", "psif_refresh_token=r"));

    expect(response.cookies.get("psif_access_token")).toBeUndefined();
    expect(response.cookies.get("psif_refresh_token")).toBeUndefined();
  });
});

function request(path: string, cookie: string): NextRequest {
  return new NextRequest(`http://localhost${path}`, { headers: { cookie } });
}

function forwardedHeader(response: Response, name: string): string | null {
  return response.headers.get(`x-middleware-request-${name}`);
}

function token(expiresInSeconds: number): string {
  const payload = Buffer.from(
    JSON.stringify({ exp: Math.floor(Date.now() / 1000) + expiresInSeconds }),
  ).toString("base64url");

  return `header.${payload}.signature`;
}
