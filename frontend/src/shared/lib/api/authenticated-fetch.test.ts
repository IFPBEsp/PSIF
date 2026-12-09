import { afterEach, describe, expect, it, vi } from "vitest";

import { authenticatedFetch } from "./authenticated-fetch";
import { backendFetch } from "./backend-client";
import { refreshSession } from "./refresh-token";

vi.mock("./backend-client", () => ({
  backendFetch: vi.fn(),
}));

vi.mock("./refresh-token", () => ({
  refreshSession: vi.fn(),
}));

describe("authenticatedFetch", () => {
  afterEach(() => {
    vi.mocked(backendFetch).mockReset();
    vi.mocked(refreshSession).mockReset();
  });

  it("attaches the access token", async () => {
    vi.mocked(backendFetch).mockResolvedValue({ id: "1" });

    await authenticatedFetch("/auth/me", { accessToken: "acesso" });

    const [, options] = vi.mocked(backendFetch).mock.calls[0] ?? [];
    const headers = new Headers(options?.headers);

    expect(headers.get("Authorization")).toBe("Bearer acesso");
  });

  it("refreshes once and retries the original request", async () => {
    vi.mocked(backendFetch)
      .mockRejectedValueOnce({ type: "about:blank", status: 401, title: "Não autenticado" })
      .mockResolvedValueOnce({ id: "1" });
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo", refreshToken: "refresh-2" });

    const result = await authenticatedFetch("/auth/me", {
      accessToken: "antigo",
      refreshToken: "refresh-1",
    });

    expect(result).toEqual({
      data: { id: "1" },
      tokens: { accessToken: "novo", refreshToken: "refresh-2" },
    });
    expect(refreshSession).toHaveBeenCalledWith("refresh-1");
    expect(backendFetch).toHaveBeenCalledTimes(2);

    const [, retryOptions] = vi.mocked(backendFetch).mock.calls[1] ?? [];
    expect(new Headers(retryOptions?.headers).get("Authorization")).toBe("Bearer novo");
  });

  it("does not refresh when the session was ended", async () => {
    const sessionEnded = { type: "urn:psif:auth:session-ended", status: 401 };

    vi.mocked(backendFetch).mockRejectedValue(sessionEnded);

    await expect(
      authenticatedFetch("/auth/me", { accessToken: "a", refreshToken: "r" }),
    ).rejects.toBe(sessionEnded);
    expect(refreshSession).not.toHaveBeenCalled();
  });

  it("does not refresh without a refresh token", async () => {
    const unauthorized = { type: "about:blank", status: 401 };

    vi.mocked(backendFetch).mockRejectedValue(unauthorized);

    await expect(authenticatedFetch("/auth/me", { accessToken: "a" })).rejects.toBe(unauthorized);
    expect(refreshSession).not.toHaveBeenCalled();
  });

  it("propagates refresh failures", async () => {
    const refreshError = { type: "urn:psif:auth:account-disabled", status: 401 };

    vi.mocked(backendFetch).mockRejectedValue({ type: "about:blank", status: 401 });
    vi.mocked(refreshSession).mockRejectedValue(refreshError);

    await expect(
      authenticatedFetch("/auth/me", { accessToken: "a", refreshToken: "r" }),
    ).rejects.toBe(refreshError);
    expect(backendFetch).toHaveBeenCalledTimes(1);
  });
});
