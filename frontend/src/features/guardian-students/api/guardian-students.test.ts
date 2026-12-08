import { cookies } from "next/headers";
import { afterEach, describe, expect, it, vi } from "vitest";

import { getCurrentSession } from "@/features/auth/api/current-user";
import type { AuthenticatedUser } from "@/features/auth/types/session";
import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";

import { getGuardianStudentsContext, getSelectedStudent } from "./guardian-students";

vi.mock("next/headers", () => ({ cookies: vi.fn() }));

vi.mock("@/features/auth/api/current-user", () => ({ getCurrentSession: vi.fn() }));

vi.mock("@/shared/lib/api/authenticated-fetch", () => ({ authenticatedFetch: vi.fn() }));

const ana = { id: "aluno-ana", name: "Ana", className: "2º TIN 2026" };
const bruno = { id: "aluno-bruno", name: "Bruno", className: null };

function signIn(role: string, id = "maria") {
  const user: AuthenticatedUser = {
    id,
    name: "Maria",
    email: "maria@email.com",
    role,
    status: "ACTIVE",
    permissions: [],
  };
  vi.mocked(getCurrentSession).mockResolvedValue({ status: "authenticated", user });
}

function withCookies(values: Record<string, string>) {
  vi.mocked(cookies).mockResolvedValue({
    get: (name: string) => (values[name] ? { value: values[name] } : undefined),
  } as unknown as Awaited<ReturnType<typeof cookies>>);
}

describe("getGuardianStudentsContext", () => {
  afterEach(() => {
    vi.resetAllMocks();
  });

  it("lists the guardian students and validates the cookie choice", async () => {
    signIn("GUARDIAN");
    withCookies({ psif_access_token: "acesso", psif_selected_student: "maria.aluno-bruno" });
    vi.mocked(authenticatedFetch).mockResolvedValue({ data: [ana, bruno] });

    expect(await getGuardianStudentsContext()).toEqual({
      userId: "maria",
      students: [ana, bruno],
      selected: bruno,
    });
    expect(authenticatedFetch).toHaveBeenCalledWith("/me/students", {
      accessToken: "acesso",
      cache: "no-store",
    });
  });

  it("ignores the choice left by another user", async () => {
    signIn("GUARDIAN", "paulo");
    withCookies({ psif_access_token: "acesso", psif_selected_student: "maria.aluno-bruno" });
    vi.mocked(authenticatedFetch).mockResolvedValue({ data: [ana, bruno] });

    expect(await getSelectedStudent()).toBeNull();
  });

  it("does not call the backend for other profiles", async () => {
    signIn("TEACHER");
    withCookies({ psif_access_token: "acesso" });

    expect(await getGuardianStudentsContext()).toBeNull();
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });

  it("does not call the backend without a session", async () => {
    vi.mocked(getCurrentSession).mockResolvedValue({ status: "session-ended" });

    expect(await getSelectedStudent()).toBeNull();
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });
});
