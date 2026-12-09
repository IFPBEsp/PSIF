import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { backendStream } from "@/shared/lib/api/backend-stream";
import { refreshSession } from "@/shared/lib/api/refresh-token";

import { GET } from "./route";

vi.mock("@/shared/lib/api/backend-stream", () => ({
  backendStream: vi.fn(),
}));

vi.mock("@/shared/lib/api/refresh-token", () => ({
  refreshSession: vi.fn(),
}));

const FILE_ID = "4c7b0b1e-6f0e-4b8f-9a3e-2d1f0c9b8a7d";

describe("GET /api/files/[id]/content", () => {
  afterEach(() => {
    vi.mocked(backendStream).mockReset();
    vi.mocked(refreshSession).mockReset();
  });

  it("streams the content with only the allowed headers", async () => {
    vi.mocked(backendStream).mockResolvedValue(
      new Response(new Uint8Array([1, 2, 3]), {
        headers: {
          "Content-Type": "image/png",
          "Content-Length": "3",
          "Content-Disposition": 'inline; filename="foto.png"',
          "X-Content-Type-Options": "nosniff",
          "Cache-Control": "private, no-store",
          "X-Amz-Request-Id": "interno",
          Server: "MinIO",
        },
      }),
    );

    const response = await GET(request(), context(FILE_ID));

    expect(response.status).toBe(200);
    expect(new Uint8Array(await response.arrayBuffer())).toEqual(new Uint8Array([1, 2, 3]));
    expect(response.headers.get("content-type")).toBe("image/png");
    expect(response.headers.get("content-disposition")).toBe('inline; filename="foto.png"');
    expect(response.headers.get("x-content-type-options")).toBe("nosniff");
    expect(response.headers.get("x-amz-request-id")).toBeNull();
    expect(response.headers.get("server")).toBeNull();
    expect(response.headers.get("location")).toBeNull();
    const [path, options] = vi.mocked(backendStream).mock.calls[0] ?? [];
    expect(path).toBe(`/files/${FILE_ID}/content`);
    expect(new Headers(options?.headers).get("Authorization")).toBe("Bearer acesso");
  });

  it("answers a hidden file as not found", async () => {
    vi.mocked(backendStream).mockRejectedValue({
      type: "about:blank",
      title: "Recurso não encontrado",
      status: 404,
      detail: "Arquivo não encontrado.",
    });

    const response = await GET(request(), context(FILE_ID));

    expect(response.status).toBe(404);
    expect(await response.json()).toMatchObject({ detail: "Arquivo não encontrado." });
  });

  it("does not call the backend for an invalid id", async () => {
    const response = await GET(request(), context("../../etc"));

    expect(response.status).toBe(404);
    expect(backendStream).not.toHaveBeenCalled();
  });

  it("renews the session once and retries the download", async () => {
    vi.mocked(backendStream)
      .mockRejectedValueOnce({
        type: "about:blank",
        title: "Não autenticado",
        status: 401,
        detail: "x",
      })
      .mockResolvedValueOnce(
        new Response("ok", { headers: { "Content-Type": "application/pdf" } }),
      );
    vi.mocked(refreshSession).mockResolvedValue({ accessToken: "novo", refreshToken: "novo-r" });

    const response = await GET(request(), context(FILE_ID));

    expect(response.status).toBe(200);
    expect(response.cookies.get("psif_access_token")?.value).toBe("novo");
    expect(backendStream).toHaveBeenCalledTimes(2);
  });
});

function request(): NextRequest {
  return new NextRequest(`http://localhost/api/files/${FILE_ID}/content`, {
    headers: { cookie: "psif_access_token=acesso; psif_refresh_token=refresh" },
  });
}

function context(id: string) {
  return { params: Promise.resolve({ id }) };
}
