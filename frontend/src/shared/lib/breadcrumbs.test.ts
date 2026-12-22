import { describe, expect, it } from "vitest";

import type { NavigationItem } from "@/config/navigation.config";

import { buildBreadcrumbs } from "./breadcrumbs";

const itemWithoutDetail: NavigationItem = {
  id: "items",
  label: "Itens",
  href: "/items",
  icon: "psif-menu",
  roles: ["PSYCHOPEDAGOGUE"],
  available: true,
  hasDetailPage: false,
};

describe("buildBreadcrumbs", () => {
  it("names the profile section after the student role", () => {
    expect(buildBreadcrumbs("/profile/edit", "STUDENT")).toEqual([
      { label: "Meu perfil", href: "/profile" },
      { label: "Editar" },
    ]);
  });

  it("names the profile section after the guardian role", () => {
    expect(buildBreadcrumbs("/profile/edit", "GUARDIAN")).toEqual([
      { label: "Perfil do aluno", href: "/profile" },
      { label: "Editar" },
    ]);
  });

  it("builds the trail of a section with dynamic and known segments", () => {
    expect(buildBreadcrumbs("/students/123/edit", "PSYCHOPEDAGOGUE")).toEqual([
      { label: "Alunos", href: "/students" },
      { label: "Detalhes", href: "/students/123" },
      { label: "Editar" },
    ]);
  });

  it("skips the identifier when the section has no detail page", () => {
    expect(buildBreadcrumbs("/items/123/edit", "PSYCHOPEDAGOGUE", [itemWithoutDetail])).toEqual([
      { label: "Itens", href: "/items" },
      { label: "Editar" },
    ]);
  });

  it("keeps known segments of a section without detail page", () => {
    expect(buildBreadcrumbs("/items/new", "PSYCHOPEDAGOGUE", [itemWithoutDetail])).toEqual([
      { label: "Itens", href: "/items" },
      { label: "Novo" },
    ]);
  });

  it("omits the trail when only the identifier is left", () => {
    expect(buildBreadcrumbs("/items/123", "PSYCHOPEDAGOGUE", [itemWithoutDetail])).toEqual([]);
  });

  it("omits the trail on the section root", () => {
    expect(buildBreadcrumbs("/students", "TEACHER")).toEqual([]);
    expect(buildBreadcrumbs("/", "TEACHER")).toEqual([]);
  });

  it("omits the trail for a section outside the role", () => {
    expect(buildBreadcrumbs("/staff/new", "TEACHER")).toEqual([]);
  });
});
