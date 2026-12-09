import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { backendFetch } from "@/shared/lib/api/backend-client";

import { POST } from "./route";

vi.mock("@/shared/lib/api/backend-client", () => ({
  backendFetch: vi.fn(),
}));

describe("POST /api/auth/dev-login", () => {
  afterEach(() => {
    vi.unstubAllEnvs();
    vi.mocked(backendFetch).mockReset();
  });

  it("authenticates the seed account in dev and stores the cookies", async () => {
    vi.stubEnv("APP_ENV", "dev");
    vi.mocked(backendFetch).mockResolvedValue({ accessToken: "a", refreshToken: "r" });

    const response = await POST(request({ userId: "10000000-0000-0000-0000-000000000001" }));

    expect(response.status).toBe(204);
    expect(response.cookies.get("psif_access_token")?.value).toBe("a");
    expect(backendFetch).toHaveBeenCalledWith("/auth/dev-login", {
      method: "POST",
      body: JSON.stringify({ userId: "10000000-0000-0000-0000-000000000001" }),
    });
  });

  it("keeps the chosen student when the login returns to a screen", async () => {
    vi.stubEnv("APP_ENV", "dev");
    vi.mocked(backendFetch).mockResolvedValue({ accessToken: "a", refreshToken: "r" });

    const response = await POST(request({ userId: "maria", next: "/?aba=1" }));

    expect(response.status).toBe(204);
    expect(response.cookies.get("psif_selected_student")).toBeUndefined();
  });

  it("clears the chosen student on a login without return path", async () => {
    vi.stubEnv("APP_ENV", "dev");
    vi.mocked(backendFetch).mockResolvedValue({ accessToken: "a", refreshToken: "r" });

    const response = await POST(request({ userId: "maria" }));

    expect(response.cookies.get("psif_selected_student")?.maxAge).toBe(0);
  });

  it("is not found outside dev", async () => {
    vi.stubEnv("APP_ENV", "production");

    const response = await POST(request({ userId: "10000000-0000-0000-0000-000000000001" }));

    expect(response.status).toBe(404);
    expect(backendFetch).not.toHaveBeenCalled();
  });

  it("rejects a payload without the account", async () => {
    vi.stubEnv("APP_ENV", "dev");

    const response = await POST(request({}));

    expect(response.status).toBe(400);
    expect(backendFetch).not.toHaveBeenCalled();
  });
});

function request(body: unknown): NextRequest {
  return new NextRequest("http://localhost/api/auth/dev-login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
}
