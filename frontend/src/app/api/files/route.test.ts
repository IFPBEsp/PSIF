import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";

import { GET, POST } from "./route";

vi.mock("@/shared/lib/api/authenticated-fetch", () => ({
  authenticatedFetch: vi.fn(),
}));

const OWNER_ID = "4c7b0b1e-6f0e-4b8f-9a3e-2d1f0c9b8a7d";
const QUERY = `ownerType=STUDENT_PHOTO&ownerId=${OWNER_ID}`;

describe("/api/files", () => {
  afterEach(() => {
    vi.mocked(authenticatedFetch).mockReset();
  });

  it("lists the files of the owner with the session", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({ data: [{ id: "1", name: "foto.png" }] });

    const response = await GET(request(`?${QUERY}`));

    expect(response.status).toBe(200);
    expect(await response.json()).toEqual([{ id: "1", name: "foto.png" }]);
    expect(authenticatedFetch).toHaveBeenCalledWith(`/files?${QUERY}`, {
      accessToken: "acesso",
      refreshToken: "refresh",
      cache: "no-store",
    });
  });

  it("rejects a malformed owner without calling the backend", async () => {
    const response = await GET(request("?ownerType=../x&ownerId=1"));

    expect(response.status).toBe(400);
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });

  it("keeps not found from the backend as not found", async () => {
    vi.mocked(authenticatedFetch).mockRejectedValue({
      type: "about:blank",
      title: "Recurso não encontrado",
      status: 404,
      detail: "Registro não encontrado.",
    });

    const response = await GET(request(`?${QUERY}`));

    expect(response.status).toBe(404);
  });

  it("forwards the upload and updates the cookies when the session was renewed", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({
      data: { id: "1", name: "foto.png" },
      tokens: { accessToken: "novo", refreshToken: "novo-r" },
    });

    const response = await POST(upload(new File(["png"], "foto.png", { type: "image/png" })));

    expect(response.status).toBe(201);
    expect(response.cookies.get("psif_access_token")?.value).toBe("novo");
    const [path, options] = vi.mocked(authenticatedFetch).mock.calls[0] ?? [];
    expect(path).toBe(`/files?${QUERY}`);
    expect(options?.method).toBe("POST");
    expect(options?.body).toBeInstanceOf(FormData);
    expect((options?.body as FormData).get("file")).toBeInstanceOf(File);
  });

  it("returns the backend rejection message", async () => {
    vi.mocked(authenticatedFetch).mockRejectedValue({
      type: "about:blank",
      title: "Regra de negócio violada",
      status: 422,
      detail: "A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo.",
    });

    const response = await POST(upload(new File(["%PDF-"], "foto.png", { type: "image/png" })));

    expect(response.status).toBe(422);
    expect(await response.json()).toMatchObject({
      detail: "A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo.",
    });
  });

  it("refuses a body above the upload limit before reading it", async () => {
    const response = await POST(
      new NextRequest(`http://localhost/api/files?${QUERY}`, {
        method: "POST",
        headers: { cookie: "psif_access_token=acesso", "content-length": String(50 * 1024 * 1024) },
        body: "x",
      }),
    );

    expect(response.status).toBe(413);
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });

  it("asks for a file when the form has none", async () => {
    const body = new FormData();
    body.append("outro", "valor");

    const response = await POST(
      new NextRequest(`http://localhost/api/files?${QUERY}`, { method: "POST", body }),
    );

    expect(response.status).toBe(400);
  });

  it("clears the cookies when the session ended", async () => {
    vi.mocked(authenticatedFetch).mockRejectedValue({
      type: "urn:psif:auth:session-ended",
      title: "Sessão encerrada",
      status: 401,
      detail: "Sua sessão foi encerrada.",
    });

    const response = await GET(request(`?${QUERY}`));

    expect(response.status).toBe(401);
    expect(response.cookies.get("psif_access_token")?.maxAge).toBe(0);
  });
});

function request(search: string): NextRequest {
  return new NextRequest(`http://localhost/api/files${search}`, {
    headers: { cookie: "psif_access_token=acesso; psif_refresh_token=refresh" },
  });
}

function upload(file: File): NextRequest {
  const body = new FormData();
  body.append("file", file);

  return new NextRequest(`http://localhost/api/files?${QUERY}`, {
    method: "POST",
    headers: { cookie: "psif_access_token=acesso" },
    body,
  });
}
