import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { backendStream } from "./backend-stream";

describe("backendStream", () => {
  beforeEach(() => {
    vi.stubEnv("API_INTERNAL_URL", "http://backend:8080/");
  });

  afterEach(() => {
    vi.unstubAllEnvs();
    vi.unstubAllGlobals();
  });

  it("returns the raw backend response without reading the body", async () => {
    const backendResponse = new Response(new Uint8Array([1, 2, 3]), {
      headers: { "Content-Type": "image/png" },
    });
    const fetchMock = vi.fn().mockResolvedValue(backendResponse);
    vi.stubGlobal("fetch", fetchMock);

    const response = await backendStream("/files/1/content");

    expect(response).toBe(backendResponse);
    expect(response.bodyUsed).toBe(false);
    expect(fetchMock.mock.calls[0]?.[0]).toBe("http://backend:8080/files/1/content");
    expect(fetchMock.mock.calls[0]?.[1]).toMatchObject({ redirect: "manual", cache: "no-store" });
  });

  it("throws the problem of an error response", async () => {
    vi.stubGlobal(
      "fetch",
      vi
        .fn()
        .mockResolvedValue(
          Response.json(
            {
              type: "about:blank",
              title: "Recurso não encontrado",
              status: 404,
              detail: "Arquivo não encontrado.",
            },
            { status: 404 },
          ),
        ),
    );

    await expect(backendStream("/files/1/content")).rejects.toMatchObject({
      status: 404,
      detail: "Arquivo não encontrado.",
    });
  });

  it("never follows a redirect from the backend", async () => {
    vi.stubGlobal(
      "fetch",
      vi
        .fn()
        .mockResolvedValue(
          new Response(null, {
            status: 302,
            headers: { Location: "http://minio:9000/psif-files/x" },
          }),
        ),
    );

    await expect(backendStream("/files/1/content")).rejects.toMatchObject({ status: 502 });
  });
});
