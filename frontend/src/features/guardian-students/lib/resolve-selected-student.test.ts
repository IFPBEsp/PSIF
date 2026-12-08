import { describe, expect, it } from "vitest";

import type { GuardianStudent } from "@/features/guardian-students/types/guardian-student.types";

import { canChangeStudent, resolveSelectedStudent } from "./resolve-selected-student";

const ana: GuardianStudent = { id: "aluno-ana", name: "Ana", className: "2º TIN 2026" };
const bruno: GuardianStudent = { id: "aluno-bruno", name: "Bruno", className: null };

describe("resolveSelectedStudent", () => {
  it("picks the only student automatically, even without a choice", () => {
    expect(resolveSelectedStudent([ana], null, "maria")).toEqual(ana);
  });

  it("picks the only student even when the cookie points to another one", () => {
    expect(
      resolveSelectedStudent([ana], { userId: "maria", studentId: "aluno-bruno" }, "maria"),
    ).toEqual(ana);
  });

  it("uses the choice of the same user when the student is on the list", () => {
    expect(
      resolveSelectedStudent([ana, bruno], { userId: "maria", studentId: "aluno-bruno" }, "maria"),
    ).toEqual(bruno);
  });

  it("ignores the choice of another user", () => {
    expect(
      resolveSelectedStudent([ana, bruno], { userId: "paulo", studentId: "aluno-bruno" }, "maria"),
    ).toBeNull();
  });

  it("ignores a student that is no longer on the list", () => {
    expect(
      resolveSelectedStudent([ana, bruno], { userId: "maria", studentId: "aluno-carla" }, "maria"),
    ).toBeNull();
  });

  it("has no student without a choice and more than one student", () => {
    expect(resolveSelectedStudent([ana, bruno], null, "maria")).toBeNull();
  });
});

describe("canChangeStudent", () => {
  it("offers the change only with more than one student", () => {
    expect(canChangeStudent([ana])).toBe(false);
    expect(canChangeStudent([ana, bruno])).toBe(true);
  });
});
