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

function token(expiresInSeconds: number): string {
  const payload = Buffer.from(
    JSON.stringify({ exp: Math.floor(Date.now() / 1000) + expiresInSeconds }),
  ).toString("base64url");

  return `header.${payload}.signature`;
}
