import { describe, expect, it } from "vitest";

import { buildBreadcrumbs } from "./breadcrumbs";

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

  it("omits the trail on the section root", () => {
    expect(buildBreadcrumbs("/students", "TEACHER")).toEqual([]);
    expect(buildBreadcrumbs("/", "TEACHER")).toEqual([]);
  });

  it("omits the trail for a section outside the role", () => {
    expect(buildBreadcrumbs("/staff/new", "TEACHER")).toEqual([]);
  });
});
