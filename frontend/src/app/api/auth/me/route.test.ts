import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";

import { GET } from "./route";

vi.mock("@/shared/lib/api/authenticated-fetch", () => ({
  authenticatedFetch: vi.fn(),
}));

describe("GET /api/auth/me", () => {
  afterEach(() => {
    vi.mocked(authenticatedFetch).mockReset();
  });

  it("returns the identity of the current session", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({
      data: { id: "1", name: "Ana", email: "ana@ifpb.edu.br", role: "PSYCHOPEDAGOGUE" },
    });

    const response = await GET(request("psif_access_token=acesso"));
    const body = await response.json();

    expect(response.status).toBe(200);
    expect(body).toMatchObject({ name: "Ana" });
    expect(authenticatedFetch).toHaveBeenCalledWith("/auth/me", {
      accessToken: "acesso",
      refreshToken: undefined,
      cache: "no-store",
    });
  });

  it("updates the cookies when the access token was renewed", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({
      data: { id: "1" },
      tokens: { accessToken: "novo", refreshToken: "novo-r" },
    });

    const response = await GET(request("psif_access_token=antigo; psif_refresh_token=r"));

    expect(response.cookies.get("psif_access_token")?.value).toBe("novo");
    expect(response.cookies.get("psif_refresh_token")?.value).toBe("novo-r");
  });

  it("clears the cookies when the session ended", async () => {
    vi.mocked(authenticatedFetch).mockRejectedValue({
      type: "urn:psif:auth:session-ended",
      title: "Sessão encerrada",
      status: 401,
      detail: "Sua sessão foi encerrada.",
    });

    const response = await GET(request("psif_access_token=acesso"));

    expect(response.status).toBe(401);
    expect(response.cookies.get("psif_access_token")?.maxAge).toBe(0);
    expect(await response.json()).toMatchObject({ type: "urn:psif:auth:session-ended" });
  });
});

function request(cookie: string): NextRequest {
  return new NextRequest("http://localhost/api/auth/me", {
    headers: { cookie },
  });
}
