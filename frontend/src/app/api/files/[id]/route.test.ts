import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";

import { DELETE } from "./route";

vi.mock("@/shared/lib/api/authenticated-fetch", () => ({
  authenticatedFetch: vi.fn(),
}));

const FILE_ID = "4c7b0b1e-6f0e-4b8f-9a3e-2d1f0c9b8a7d";

describe("DELETE /api/files/[id]", () => {
  afterEach(() => {
    vi.mocked(authenticatedFetch).mockReset();
  });

  it("removes the file", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({ data: undefined });

    const response = await DELETE(request(), context(FILE_ID));

    expect(response.status).toBe(204);
    expect(authenticatedFetch).toHaveBeenCalledWith(`/files/${FILE_ID}`, {
      accessToken: "acesso",
      refreshToken: undefined,
      method: "DELETE",
      cache: "no-store",
    });
  });

  it("keeps access denied from the backend", async () => {
    vi.mocked(authenticatedFetch).mockRejectedValue({
      type: "urn:psif:auth:access-denied",
      title: "Acesso negado",
      status: 403,
      detail: "Você não tem acesso a esta tela.",
    });

    const response = await DELETE(request(), context(FILE_ID));

    expect(response.status).toBe(403);
  });

  it("does not call the backend for an invalid id", async () => {
    const response = await DELETE(request(), context("nao-e-uuid"));

    expect(response.status).toBe(404);
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });
});

function request(): NextRequest {
  return new NextRequest(`http://localhost/api/files/${FILE_ID}`, {
    method: "DELETE",
    headers: { cookie: "psif_access_token=acesso" },
  });
}

function context(id: string) {
  return { params: Promise.resolve({ id }) };
}
