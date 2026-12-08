import { describe, expect, it } from "vitest";

import type { AuthenticatedUser } from "@/features/auth/types/session";

import { decideRouteAccess } from "./route-access";

const teacher: AuthenticatedUser = {
  id: "professor",
  name: "Professor",
  email: "professor@ifpb.edu.br",
  role: "TEACHER",
  status: "ACTIVE",
  permissions: ["STUDENTS_LIST"],
};

const student: AuthenticatedUser = { ...teacher, id: "aluno", role: "STUDENT", permissions: [] };

describe("decideRouteAccess", () => {
  it("allows the user with role and permission of the route", () => {
    expect(decideRouteAccess({ status: "authenticated", user: teacher }, "/students")).toEqual({
      allowed: true,
      user: teacher,
    });
  });

  it("denies the user without the role of the route", () => {
    expect(decideRouteAccess({ status: "authenticated", user: student }, "/students")).toEqual({
      allowed: false,
    });
  });

  it("denies the user without the permission of the route", () => {
    expect(decideRouteAccess({ status: "authenticated", user: teacher }, "/students/new")).toEqual({
      allowed: false,
    });
  });

  it("denies when there is no authenticated session", () => {
    expect(decideRouteAccess({ status: "unauthenticated" }, "/")).toEqual({ allowed: false });
    expect(decideRouteAccess({ status: "session-ended" }, "/")).toEqual({ allowed: false });
  });
});
