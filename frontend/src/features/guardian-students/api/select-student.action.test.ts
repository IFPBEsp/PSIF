import { cookies } from "next/headers";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { getCurrentSession } from "@/features/auth/api/current-user";
import { getGuardianStudentsContext } from "@/features/guardian-students/api/guardian-students";
import type { GuardianStudentsContext } from "@/features/guardian-students/types/guardian-student.types";
import { ACCESS_DISABLED_TYPE, SESSION_ENDED_TYPE } from "@/shared/lib/api/session-state";

import { selectStudentAction } from "./select-student.action";

vi.mock("next/headers", () => ({ cookies: vi.fn() }));

vi.mock("@/features/auth/api/current-user", () => ({ getCurrentSession: vi.fn() }));

vi.mock("@/features/guardian-students/api/guardian-students", () => ({
  getGuardianStudentsContext: vi.fn(),
}));

const setCookie = vi.fn();

const context: GuardianStudentsContext = {
  userId: "maria",
  students: [
    { id: "aluno-ana", name: "Ana", className: "2º TIN 2026" },
    { id: "aluno-bruno", name: "Bruno", className: null },
  ],
  selected: null,
};

describe("selectStudentAction", () => {
  beforeEach(() => {
    vi.mocked(cookies).mockResolvedValue({ set: setCookie } as unknown as Awaited<
      ReturnType<typeof cookies>
    >);
    vi.mocked(getCurrentSession).mockResolvedValue({
      status: "authenticated",
      user: {
        id: "maria",
        name: "Maria",
        email: "maria@email.com",
        role: "GUARDIAN",
        status: "ACTIVE",
        permissions: [],
      },
    });
    vi.mocked(getGuardianStudentsContext).mockResolvedValue(context);
  });

  afterEach(() => {
    vi.resetAllMocks();
  });

  it("stores the student of the guardian list with the session user", async () => {
    const result = await selectStudentAction("aluno-bruno");

    expect(result).toEqual({ ok: true, data: undefined });
    expect(setCookie).toHaveBeenCalledWith(
      "psif_selected_student",
      "maria.aluno-bruno",
      expect.objectContaining({ httpOnly: true, sameSite: "lax", path: "/" }),
    );
  });

  it("rejects a student outside the guardian list", async () => {
    const result = await selectStudentAction("aluno-de-outra-familia");

    expect(result).toMatchObject({ ok: false, error: { status: 422 } });
    expect(setCookie).not.toHaveBeenCalled();
  });

  it("rejects an invalid input", async () => {
    const result = await selectStudentAction({ id: "aluno-ana" });

    expect(result).toMatchObject({ ok: false, error: { status: 422 } });
    expect(setCookie).not.toHaveBeenCalled();
  });

  it("refuses when there is no guardian context", async () => {
    vi.mocked(getGuardianStudentsContext).mockResolvedValue(null);

    const result = await selectStudentAction("aluno-ana");

    expect(result).toMatchObject({ ok: false, error: { status: 403 } });
    expect(setCookie).not.toHaveBeenCalled();
  });

  it("reports the ended session", async () => {
    vi.mocked(getCurrentSession).mockResolvedValue({ status: "session-ended" });

    const result = await selectStudentAction("aluno-ana");

    expect(result).toMatchObject({ ok: false, error: { status: 401, type: SESSION_ENDED_TYPE } });
    expect(getGuardianStudentsContext).not.toHaveBeenCalled();
  });

  it("reports the disabled access", async () => {
    vi.mocked(getCurrentSession).mockResolvedValue({ status: "access-disabled" });

    const result = await selectStudentAction("aluno-ana");

    expect(result).toMatchObject({ ok: false, error: { status: 401, type: ACCESS_DISABLED_TYPE } });
    expect(setCookie).not.toHaveBeenCalled();
  });
});
