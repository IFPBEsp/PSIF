import { afterEach, describe, expect, it, vi } from "vitest";

import { backendFetch } from "./backend-client";
import { refreshSession } from "./refresh-token";

vi.mock("./backend-client", () => ({
  backendFetch: vi.fn(),
}));

describe("refreshSession", () => {
  afterEach(() => {
    vi.mocked(backendFetch).mockReset();
  });

  it("posts the refresh token and returns the new tokens", async () => {
    vi.mocked(backendFetch).mockResolvedValue({
      accessToken: "novo-acesso",
      refreshToken: "novo-refresh",
    });

    await expect(refreshSession("refresh-1")).resolves.toEqual({
      accessToken: "novo-acesso",
      refreshToken: "novo-refresh",
    });
    expect(backendFetch).toHaveBeenCalledWith("/auth/refresh", {
      method: "POST",
      body: JSON.stringify({ refreshToken: "refresh-1" }),
    });
  });

  it("deduplicates parallel refreshes of the same session", async () => {
    let release: (value: { accessToken: string; refreshToken: string }) => void = () => {};
    vi.mocked(backendFetch).mockReturnValue(
      new Promise((resolve) => {
        release = resolve;
      }),
    );

    const first = refreshSession("refresh-1");
    const second = refreshSession("refresh-1");

    release({ accessToken: "a", refreshToken: "r" });

    await expect(first).resolves.toEqual({ accessToken: "a", refreshToken: "r" });
    await expect(second).resolves.toEqual({ accessToken: "a", refreshToken: "r" });
    expect(backendFetch).toHaveBeenCalledTimes(1);
  });

  it("propagates backend failures and releases the deduplication", async () => {
    vi.mocked(backendFetch).mockRejectedValueOnce({
      status: 401,
      type: "urn:psif:auth:session-ended",
    });
    vi.mocked(backendFetch).mockResolvedValueOnce({ accessToken: "a", refreshToken: "r" });

    await expect(refreshSession("refresh-1")).rejects.toMatchObject({ status: 401 });
    await expect(refreshSession("refresh-1")).resolves.toEqual({
      accessToken: "a",
      refreshToken: "r",
    });
  });
});
