import { afterEach, describe, expect, it, vi } from "vitest";

import { getSelectedStudent } from "@/features/guardian-students/api/guardian-students";
import { guardianProfile, studentProfile } from "@/test/fixtures/student-profiles";

import { getFamilyProfile } from "./family-profile";
import { getOwnStudentProfile, getStudentProfile } from "./student-profile.queries";

vi.mock("next/navigation", () => ({
  notFound: () => {
    throw new Error("not-found");
  },
  redirect: (path: string) => {
    throw new Error(`redirect:${path}`);
  },
}));

vi.mock("@/features/guardian-students/api/guardian-students", () => ({
  getSelectedStudent: vi.fn(),
}));

vi.mock("@/features/student-profile/api/student-profile.queries", () => ({
  getOwnStudentProfile: vi.fn(),
  getStudentProfile: vi.fn(),
}));

describe("getFamilyProfile", () => {
  afterEach(() => {
    vi.resetAllMocks();
  });

  it("opens the own profile of the student", async () => {
    vi.mocked(getOwnStudentProfile).mockResolvedValue(studentProfile);

    expect(await getFamilyProfile({ role: "STUDENT" })).toBe(studentProfile);
    expect(getSelectedStudent).not.toHaveBeenCalled();
  });

  it("opens the student chosen by the guardian", async () => {
    vi.mocked(getSelectedStudent).mockResolvedValue({ id: "joao", name: "João", className: null });
    vi.mocked(getStudentProfile).mockResolvedValue(guardianProfile);

    expect(await getFamilyProfile({ role: "GUARDIAN" })).toBe(guardianProfile);
    expect(getStudentProfile).toHaveBeenCalledWith("joao");
  });

  it("sends the guardian without a chosen student to the choice", async () => {
    vi.mocked(getSelectedStudent).mockResolvedValue(null);

    await expect(getFamilyProfile({ role: "GUARDIAN" })).rejects.toThrow("redirect:/");
  });

  it("shows not found when the profile is hidden", async () => {
    vi.mocked(getOwnStudentProfile).mockResolvedValue(null);

    await expect(getFamilyProfile({ role: "STUDENT" })).rejects.toThrow("not-found");
  });
});
