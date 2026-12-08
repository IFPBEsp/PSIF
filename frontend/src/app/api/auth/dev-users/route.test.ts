import { afterEach, describe, expect, it, vi } from "vitest";

import { backendFetch } from "@/shared/lib/api/backend-client";

import { GET } from "./route";

vi.mock("@/shared/lib/api/backend-client", () => ({
  backendFetch: vi.fn(),
}));

describe("GET /api/auth/dev-users", () => {
  afterEach(() => {
    vi.unstubAllEnvs();
    vi.mocked(backendFetch).mockReset();
  });

  it("lists the seed accounts in dev", async () => {
    vi.stubEnv("APP_ENV", "dev");
    vi.mocked(backendFetch).mockResolvedValue([
      { id: "1", name: "Ana", email: "ana@ifpb.edu.br", role: "PSYCHOPEDAGOGUE" },
    ]);

    const response = await GET();
    const body = await response.json();

    expect(response.status).toBe(200);
    expect(body).toHaveLength(1);
    expect(backendFetch).toHaveBeenCalledWith("/auth/dev-users", { cache: "no-store" });
  });

  it("is not found outside dev", async () => {
    vi.stubEnv("APP_ENV", "production");

    const response = await GET();

    expect(response.status).toBe(404);
    expect(backendFetch).not.toHaveBeenCalled();
  });
});
