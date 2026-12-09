import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { refreshSession } from "@/shared/lib/api/refresh-token";

import { POST } from "./route";

vi.mock("@/shared/lib/api/refresh-token", () => ({
  refreshSession: vi.fn(),
}));

describe("POST /api/auth/refresh", () => {
  afterEach(() => {
    vi.mocked(refreshSession).mockReset();
  });

  it("rotates the cookies with the renewed tokens", async () => {
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo", refreshToken: "novo-r" });

    const response = await POST(request("psif_refresh_token=antigo"));

    expect(response.status).toBe(204);
    expect(refreshSession).toHaveBeenCalledWith("antigo");
    expect(response.cookies.get("psif_access_token")?.value).toBe("novo");
    expect(response.cookies.get("psif_refresh_token")?.value).toBe("novo-r");
  });

  it("keeps the current refresh cookie when the backend only renews the access token", async () => {
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo" });

    const response = await POST(request("psif_refresh_token=antigo"));

    expect(response.status).toBe(204);
    expect(response.cookies.get("psif_access_token")?.value).toBe("novo");
    expect(response.cookies.get("psif_refresh_token")).toBeUndefined();
  });

  it("reports the session ended when the cookie is missing", async () => {
    const response = await POST(request(""));

    expect(response.status).toBe(401);
    expect(await response.json()).toMatchObject({ type: "urn:psif:auth:session-ended" });
    expect(response.cookies.get("psif_access_token")?.maxAge).toBe(0);
    expect(refreshSession).not.toHaveBeenCalled();
  });

  it("clears the cookies when the renewal fails", async () => {
    vi.mocked(refreshSession).mockRejectedValue({
      type: "urn:psif:auth:account-disabled",
      title: "Acesso desativado",
      status: 401,
      detail: "Seu acesso foi desativado.",
    });

    const response = await POST(request("psif_refresh_token=antigo"));

    expect(response.status).toBe(401);
    expect(response.cookies.get("psif_access_token")?.maxAge).toBe(0);
    expect(response.cookies.get("psif_refresh_token")?.maxAge).toBe(0);
  });
});

function request(cookie: string): NextRequest {
  return new NextRequest("http://localhost/api/auth/refresh", {
    method: "POST",
    headers: cookie ? { cookie } : undefined,
  });
}
