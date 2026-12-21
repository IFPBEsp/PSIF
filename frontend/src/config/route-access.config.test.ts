import { describe, expect, it } from "vitest";

import { seedUsers } from "@/test/fixtures/seed-users";

import { canAccessRoute, findRouteAccessRule } from "./route-access.config";

const { PSYCHOPEDAGOGUE, TEACHER, STUDENT, GUARDIAN } = seedUsers;

describe("findRouteAccessRule", () => {
  it("prefers the literal sub-route over the dynamic one", () => {
    expect(findRouteAccessRule("/students/new")?.permission).toBe("STUDENTS_CREATE");
    expect(findRouteAccessRule("/students/42")?.permission).toBe("STUDENTS_VIEW");
    expect(findRouteAccessRule("/students/42/edit")?.permission).toBe("STUDENTS_UPDATE");
  });

  it("inherits the closest rule for deeper sub-routes", () => {
    expect(findRouteAccessRule("/students/42/reports")?.permission).toBe("STUDENTS_VIEW");
  });

  it("ignores trailing slash, query and hash", () => {
    expect(findRouteAccessRule("/courses/")?.permission).toBe("COURSES_VIEW");
    expect(findRouteAccessRule("/courses/new?from=list#form")?.permission).toBe("COURSES_CREATE");
  });

  it("does not match a different section that shares a prefix", () => {
    expect(findRouteAccessRule("/students-archive")).toBeUndefined();
  });
});

describe("canAccessRoute", () => {
  it("lets every signed-in profile open routes without a rule", () => {
    for (const user of Object.values(seedUsers)) {
      for (const path of ["/", "/account", "/notifications", "/unavailable", "/access-denied"]) {
        expect(canAccessRoute(user, path), `${user.role} ${path}`).toBe(true);
      }
    }
  });

  it("gives the psychopedagogue every phase 1 registry", () => {
    for (const base of [
      "/students",
      "/classes",
      "/teachers",
      "/difficulties",
      "/courses",
      "/staff",
    ]) {
      for (const path of [base, `${base}/new`, `${base}/7`, `${base}/7/edit`]) {
        expect(canAccessRoute(PSYCHOPEDAGOGUE, path), path).toBe(true);
      }
    }
  });

  it("lets the teacher read students and classes only", () => {
    expect(canAccessRoute(TEACHER, "/students")).toBe(true);
    expect(canAccessRoute(TEACHER, "/students/7")).toBe(true);
    expect(canAccessRoute(TEACHER, "/classes")).toBe(true);
    expect(canAccessRoute(TEACHER, "/classes/7")).toBe(true);
    expect(canAccessRoute(TEACHER, "/students/new")).toBe(false);
    expect(canAccessRoute(TEACHER, "/students/7/edit")).toBe(false);
    expect(canAccessRoute(TEACHER, "/classes/new")).toBe(false);
    expect(canAccessRoute(TEACHER, "/courses")).toBe(false);
    expect(canAccessRoute(TEACHER, "/teachers")).toBe(false);
    expect(canAccessRoute(TEACHER, "/difficulties")).toBe(false);
    expect(canAccessRoute(TEACHER, "/staff")).toBe(false);
  });

  it("restricts the profile route to student and guardian", () => {
    expect(canAccessRoute(STUDENT, "/profile")).toBe(true);
    expect(canAccessRoute(GUARDIAN, "/profile")).toBe(true);
    expect(canAccessRoute(PSYCHOPEDAGOGUE, "/profile")).toBe(false);
    expect(canAccessRoute(TEACHER, "/profile")).toBe(false);
  });

  it("lets every profile open the address of a student", () => {
    for (const user of Object.values(seedUsers)) {
      expect(canAccessRoute(user, "/students/7"), user.role).toBe(true);
    }
  });

  it("keeps undeclared sub-routes of a student for the staff", () => {
    for (const user of [PSYCHOPEDAGOGUE, TEACHER]) {
      expect(canAccessRoute(user, "/students/7/unknown"), user.role).toBe(true);
    }

    for (const user of [STUDENT, GUARDIAN]) {
      expect(canAccessRoute(user, "/students/7/unknown"), user.role).toBe(false);
    }
  });

  it("blocks registries for student and guardian", () => {
    for (const user of [STUDENT, GUARDIAN]) {
      for (const path of [
        "/students",
        "/students/new",
        "/students/7/edit",
        "/classes",
        "/courses",
        "/teachers",
        "/difficulties",
        "/staff",
      ]) {
        expect(canAccessRoute(user, path), `${user.role} ${path}`).toBe(false);
      }
    }
  });
});
