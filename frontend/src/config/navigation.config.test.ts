import { describe, expect, it } from "vitest";

import { seedUsers } from "@/test/fixtures/seed-users";

import { canAccessRoute } from "./route-access.config";
import {
  availableUserMenuItems,
  isNavigationItemActive,
  menuFor,
  navigationItems,
  userMenuItems,
} from "./navigation.config";

const allAvailable = navigationItems.map((item) => ({ ...item, available: true }));

function labels(items: readonly { label: string }[]) {
  return items.map((item) => item.label);
}

describe("menuFor", () => {
  it("lists the delivered phase 1 items for each profile", () => {
    expect(labels(menuFor(seedUsers.PSYCHOPEDAGOGUE))).toEqual([
      "Início",
      "Dificuldades",
      "Cursos",
      "Equipe",
    ]);
    expect(labels(menuFor(seedUsers.TEACHER))).toEqual(["Início"]);
    expect(labels(menuFor(seedUsers.STUDENT))).toEqual(["Início", "Meu perfil"]);
    expect(labels(menuFor(seedUsers.GUARDIAN))).toEqual(["Início", "Perfil do aluno"]);
  });

  it("follows the phase 1 navigation of each profile when every screen is delivered", () => {
    expect(labels(menuFor(seedUsers.PSYCHOPEDAGOGUE, allAvailable))).toEqual([
      "Início",
      "Alunos",
      "Turmas",
      "Professores",
      "Dificuldades",
      "Cursos",
      "Equipe",
    ]);
    expect(labels(menuFor(seedUsers.TEACHER, allAvailable))).toEqual([
      "Início",
      "Alunos",
      "Turmas",
    ]);
    expect(labels(menuFor(seedUsers.STUDENT, allAvailable))).toEqual(["Início", "Meu perfil"]);
    expect(labels(menuFor(seedUsers.GUARDIAN, allAvailable))).toEqual([
      "Início",
      "Perfil do aluno",
    ]);
  });

  it("hides an item when the profile lacks its permission", () => {
    const teacherWithoutClasses = {
      ...seedUsers.TEACHER,
      permissions: seedUsers.TEACHER.permissions.filter(
        (permission) => permission !== "CLASSES_VIEW",
      ),
    };

    expect(labels(menuFor(teacherWithoutClasses, allAvailable))).toEqual(["Início", "Alunos"]);
  });

  it("shows nothing for an unknown profile", () => {
    expect(menuFor({ role: "UNKNOWN", permissions: [] }, allAvailable)).toEqual([]);
  });

  it("only links to routes the profile can open", () => {
    for (const user of Object.values(seedUsers)) {
      for (const item of menuFor(user, allAvailable)) {
        expect(canAccessRoute(user, item.href), `${user.role} ${item.href}`).toBe(true);
      }
    }
  });

  it("leaves phase 2+ destinations out of the menu", () => {
    const hrefs = navigationItems.map((item) => item.href);

    expect(hrefs).not.toContain("/appointments");
    expect(hrefs).not.toContain("/reports");
    expect(hrefs).not.toContain("/notifications");
    expect(hrefs).not.toContain("/schedule");
  });
});

describe("isNavigationItemActive", () => {
  it("matches home only on the root", () => {
    expect(isNavigationItemActive("/", "/")).toBe(true);
    expect(isNavigationItemActive("/students", "/")).toBe(false);
  });

  it("matches a section and its sub-routes", () => {
    expect(isNavigationItemActive("/students/1/edit", "/students")).toBe(true);
    expect(isNavigationItemActive("/students-old", "/students")).toBe(false);
  });
});

describe("availableUserMenuItems", () => {
  it("hides the account item while its screen is not delivered", () => {
    expect(labels(availableUserMenuItems())).toEqual([]);
  });

  it("shows the account item once its screen is delivered", () => {
    const delivered = userMenuItems.map((item) => ({ ...item, available: true }));

    expect(availableUserMenuItems(delivered)).toEqual([
      expect.objectContaining({ label: "Minha conta", href: "/account" }),
    ]);
  });
});
