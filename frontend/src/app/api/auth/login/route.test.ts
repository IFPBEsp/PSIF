import { NextRequest } from "next/server";
import { afterEach, describe, expect, it, vi } from "vitest";

import { backendFetch } from "@/shared/lib/api/backend-client";

import { POST } from "./route";

vi.mock("@/shared/lib/api/backend-client", () => ({
  backendFetch: vi.fn(),
}));

describe("POST /api/auth/login", () => {
  afterEach(() => {
    vi.mocked(backendFetch).mockReset();
  });

  it("stores the session in httpOnly cookies", async () => {
    vi.mocked(backendFetch).mockResolvedValue({
      accessToken: "acesso",
      refreshToken: "renovacao",
    });

    const response = await POST(request({ email: "ana@ifpb.edu.br", password: "Senha@123" }));

    expect(response.status).toBe(204);
    expect(response.cookies.get("psif_access_token")).toMatchObject({
      value: "acesso",
      httpOnly: true,
      sameSite: "lax",
      path: "/",
    });
    expect(response.cookies.get("psif_refresh_token")?.value).toBe("renovacao");
    expect(await response.text()).toBe("");
    expect(backendFetch).toHaveBeenCalledWith("/auth/login", {
      method: "POST",
      body: JSON.stringify({ email: "ana@ifpb.edu.br", password: "Senha@123" }),
    });
  });

  it("propagates the generic authentication failure", async () => {
    vi.mocked(backendFetch).mockRejectedValue({
      type: "about:blank",
      title: "Não autenticado",
      status: 401,
      detail: "E-mail ou senha inválidos.",
    });

    const response = await POST(request({ email: "ana@ifpb.edu.br", password: "errada" }));

    expect(response.status).toBe(401);
    expect(response.headers.get("Content-Type")).toBe("application/problem+json");
    expect(await response.json()).toMatchObject({ detail: "E-mail ou senha inválidos." });
    expect(response.cookies.get("psif_access_token")).toBeUndefined();
  });

  it("keeps the student chosen by the guardian when the login returns to a screen", async () => {
    vi.mocked(backendFetch).mockResolvedValue({ accessToken: "acesso", refreshToken: "r" });

    const response = await POST(
      request({ email: "maria@email.com", password: "Senha@123", next: "/agenda" }),
    );

    expect(response.status).toBe(204);
    expect(response.cookies.get("psif_selected_student")).toBeUndefined();
  });

  it("clears the chosen student on a login without return path", async () => {
    vi.mocked(backendFetch).mockResolvedValue({ accessToken: "acesso", refreshToken: "r" });

    const response = await POST(request({ email: "maria@email.com", password: "Senha@123" }));

    expect(response.cookies.get("psif_selected_student")?.maxAge).toBe(0);
  });

  it("does not send the return path to the backend", async () => {
    vi.mocked(backendFetch).mockResolvedValue({ accessToken: "acesso" });

    await POST(request({ email: "maria@email.com", password: "Senha@123", next: "/agenda" }));

    expect(backendFetch).toHaveBeenCalledWith("/auth/login", {
      method: "POST",
      body: JSON.stringify({ email: "maria@email.com", password: "Senha@123" }),
    });
  });

  it("rejects malformed payloads without calling the backend", async () => {
    const response = await POST(request({ email: "ana@ifpb.edu.br" }));

    expect(response.status).toBe(400);
    expect(backendFetch).not.toHaveBeenCalled();
  });
});

function request(body: unknown): NextRequest {
  return new NextRequest("http://localhost/api/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
}
