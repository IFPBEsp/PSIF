import { cookies } from "next/headers";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";

import { sendCourseCommand } from "./course-command";

vi.mock("next/headers", () => ({ cookies: vi.fn() }));
vi.mock("@/shared/lib/api/authenticated-fetch", () => ({ authenticatedFetch: vi.fn() }));

const setCookie = vi.fn();

beforeEach(() => {
  vi.resetAllMocks();
  vi.mocked(cookies).mockResolvedValue({
    get: (name: string) =>
      ({ psif_access_token: { value: "access" }, psif_refresh_token: { value: "refresh" } })[name],
    set: setCookie,
  } as never);
});

describe("sendCourseCommand", () => {
  it("sends both session tokens without cache", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({ data: { id: "1" } });

    await expect(sendCourseCommand("/courses", { method: "POST", body: "{}" })).resolves.toEqual({
      id: "1",
    });
    expect(authenticatedFetch).toHaveBeenCalledWith("/courses", {
      accessToken: "access",
      refreshToken: "refresh",
      method: "POST",
      body: "{}",
      cache: "no-store",
    });
    expect(setCookie).not.toHaveBeenCalled();
  });

  it("saves renewed tokens in the session cookies", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({
      data: {},
      tokens: { accessToken: "new-access", refreshToken: "new-refresh" },
    });

    await sendCourseCommand("/courses/1/inactivate", { method: "POST" });

    expect(setCookie).toHaveBeenCalledWith("psif_access_token", "new-access", expect.any(Object));
    expect(setCookie).toHaveBeenCalledWith("psif_refresh_token", "new-refresh", expect.any(Object));
  });
});
