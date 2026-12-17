import { describe, expect, it } from "vitest";

import { describeCourseAudit } from "./course-audit";

const ana = { id: "1", name: "Ana Paula Ferreira" };
const bia = { id: "2", name: "Beatriz Lima" };

describe("describeCourseAudit", () => {
  it("shows only who created a course never edited", () => {
    expect(
      describeCourseAudit({
        createdAt: "2026-03-10T13:00:00Z",
        createdBy: ana,
        updatedAt: null,
        updatedBy: null,
      }),
    ).toEqual(["Criado em 10/03/2026 por Ana Paula Ferreira"]);
  });

  it("adds the last edit with date and author", () => {
    expect(
      describeCourseAudit({
        createdAt: "2026-03-10T13:00:00Z",
        createdBy: ana,
        updatedAt: "2026-12-16T15:30:00Z",
        updatedBy: bia,
      }),
    ).toEqual([
      "Criado em 10/03/2026 por Ana Paula Ferreira",
      "Editado em 16/12/2026 por Beatriz Lima",
    ]);
  });

  it("uses the Brasília date near midnight UTC", () => {
    expect(
      describeCourseAudit({
        createdAt: "2026-05-02T01:30:00Z",
        createdBy: null,
        updatedAt: null,
        updatedBy: null,
      }),
    ).toEqual(["Criado em 01/05/2026"]);
  });
});
