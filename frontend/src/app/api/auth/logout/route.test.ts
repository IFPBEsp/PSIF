import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { backendFetch } from "@/shared/lib/api/backend-client";
import { refreshSession } from "@/shared/lib/api/refresh-token";

import { POST } from "./route";

vi.mock("@/shared/lib/api/backend-client", () => ({
  backendFetch: vi.fn(),
}));

vi.mock("@/shared/lib/api/refresh-token", () => ({
  refreshSession: vi.fn(),
}));

describe("POST /api/auth/logout", () => {
  afterEach(() => {
    vi.mocked(backendFetch).mockReset();
    vi.mocked(refreshSession).mockReset();
  });

  it("ends the backend session and clears the cookies", async () => {
    vi.mocked(backendFetch).mockResolvedValue(undefined);

    const response = await POST(request("psif_access_token=acesso"));

    expect(response.status).toBe(204);
    expect(backendFetch).toHaveBeenCalledWith("/auth/logout", {
      method: "POST",
      headers: { Authorization: "Bearer acesso" },
    });
    expect(refreshSession).not.toHaveBeenCalled();
    expect(response.cookies.get("psif_access_token")?.maxAge).toBe(0);
    expect(response.cookies.get("psif_refresh_token")?.maxAge).toBe(0);
    expect(response.cookies.get("psif_selected_student")?.maxAge).toBe(0);
  });

  it("clears the cookies even when the backend fails", async () => {
    vi.mocked(backendFetch).mockRejectedValue({ status: 500, type: "about:blank" });

    const response = await POST(request("psif_access_token=acesso; psif_refresh_token=renovacao"));

    expect(response.status).toBe(204);
    expect(refreshSession).not.toHaveBeenCalled();
    expect(response.cookies.get("psif_access_token")?.maxAge).toBe(0);
  });

  it("renews the session before the logout when the access token expired", async () => {
    vi.mocked(backendFetch)
      .mockRejectedValueOnce({ status: 401, type: "urn:psif:auth:session-ended" })
      .mockResolvedValueOnce(undefined);
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo" });

    const response = await POST(
      request("psif_access_token=expirado; psif_refresh_token=renovacao"),
    );

    expect(refreshSession).toHaveBeenCalledWith("renovacao");
    expect(vi.mocked(backendFetch).mock.calls[1]).toEqual([
      "/auth/logout",
      { method: "POST", headers: { Authorization: "Bearer novo" } },
    ]);
    expect(response.status).toBe(204);
    expect(response.cookies.get("psif_refresh_token")?.maxAge).toBe(0);
  });

  it("ends the backend session with the refresh token when the access cookie is gone", async () => {
    vi.mocked(backendFetch).mockResolvedValue(undefined);
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo" });

    const response = await POST(request("psif_refresh_token=renovacao"));

    expect(refreshSession).toHaveBeenCalledWith("renovacao");
    expect(backendFetch).toHaveBeenCalledWith("/auth/logout", {
      method: "POST",
      headers: { Authorization: "Bearer novo" },
    });
    expect(response.status).toBe(204);
  });

  it("does not touch the backend when there is no session", async () => {
    const response = await POST(request(""));

    expect(backendFetch).not.toHaveBeenCalled();
    expect(refreshSession).not.toHaveBeenCalled();
    expect(response.status).toBe(204);
    expect(response.cookies.get("psif_selected_student")?.maxAge).toBe(0);
  });
});

function request(cookie: string): NextRequest {
  return new NextRequest("http://localhost/api/auth/logout", {
    method: "POST",
    headers: cookie ? { cookie } : undefined,
  });
}
