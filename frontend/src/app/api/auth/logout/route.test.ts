import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { backendFetch } from "@/shared/lib/api/backend-client";

import { POST } from "./route";

vi.mock("@/shared/lib/api/backend-client", () => ({
  backendFetch: vi.fn(),
}));

describe("POST /api/auth/logout", () => {
  afterEach(() => {
    vi.mocked(backendFetch).mockReset();
  });

  it("ends the backend session and clears the cookies", async () => {
    vi.mocked(backendFetch).mockResolvedValue(undefined);

    const response = await POST(request("psif_access_token=acesso"));

    expect(response.status).toBe(204);
    expect(backendFetch).toHaveBeenCalledWith("/auth/logout", {
      method: "POST",
      headers: { Authorization: "Bearer acesso" },
    });
    expect(response.cookies.get("psif_access_token")?.maxAge).toBe(0);
    expect(response.cookies.get("psif_refresh_token")?.maxAge).toBe(0);
  });

  it("clears the cookies even when the backend fails", async () => {
    vi.mocked(backendFetch).mockRejectedValue(new Error("indisponível"));

    const response = await POST(request("psif_access_token=acesso"));

    expect(response.status).toBe(204);
    expect(response.cookies.get("psif_access_token")?.maxAge).toBe(0);
  });
});

function request(cookie: string): NextRequest {
  return new NextRequest("http://localhost/api/auth/logout", {
    method: "POST",
    headers: { cookie },
  });
}
