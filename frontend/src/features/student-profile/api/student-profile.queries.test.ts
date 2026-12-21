import { cookies } from "next/headers";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import { authenticatedFetch } from "@/shared/lib/api/authenticated-fetch";
import { studentProfile, teacherProfile } from "@/test/fixtures/student-profiles";

import { getOwnStudentProfile, getStudentProfile } from "./student-profile.queries";

vi.mock("next/headers", () => ({ cookies: vi.fn() }));

vi.mock("@/shared/lib/api/authenticated-fetch", () => ({ authenticatedFetch: vi.fn() }));

const STUDENT_ID = "50000000-0000-0000-0000-000000000001";

function problem(status: number) {
  return { type: "about:blank", title: "Erro", status, detail: "Detalhe" };
}

describe("student profile queries", () => {
  beforeEach(() => {
    vi.mocked(cookies).mockResolvedValue({
      get: (name: string) => (name === "psif_access_token" ? { value: "acesso" } : undefined),
    } as unknown as Awaited<ReturnType<typeof cookies>>);
  });

  afterEach(() => {
    vi.resetAllMocks();
  });

  it("reads the profile of a student with the session token", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({ data: teacherProfile });

    expect(await getStudentProfile(STUDENT_ID)).toEqual(teacherProfile);
    expect(authenticatedFetch).toHaveBeenCalledWith(`/students/${STUDENT_ID}/profile`, {
      accessToken: "acesso",
      cache: "no-store",
    });
  });

  it("treats a malformed id as not found without calling the backend", async () => {
    expect(await getStudentProfile("7")).toBeNull();
    expect(authenticatedFetch).not.toHaveBeenCalled();
  });

  it("returns null when the backend hides the student", async () => {
    vi.mocked(authenticatedFetch).mockRejectedValue(problem(404));

    expect(await getStudentProfile(STUDENT_ID)).toBeNull();
  });

  it("lets other failures reach the error screen", async () => {
    vi.mocked(authenticatedFetch).mockRejectedValue(problem(500));

    await expect(getStudentProfile(STUDENT_ID)).rejects.toMatchObject({ status: 500 });
  });

  it("reads the profile of the signed-in student", async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue({ data: studentProfile });

    expect(await getOwnStudentProfile()).toEqual(studentProfile);
    expect(authenticatedFetch).toHaveBeenCalledWith("/me/student-profile", {
      accessToken: "acesso",
      cache: "no-store",
    });
  });
});
