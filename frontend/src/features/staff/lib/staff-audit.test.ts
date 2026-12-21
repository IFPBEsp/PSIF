import { describe, expect, it } from "vitest";

import { describeStaffMemberAudit } from "./staff-audit";

const ana = { id: "1", name: "Ana Paula Ferreira" };
const carla = { id: "2", name: "Carla Mendes" };

describe("describeStaffMemberAudit", () => {
  it("shows only the creation date for the first account, without author", () => {
    expect(
      describeStaffMemberAudit({
        createdAt: "2026-02-01T13:00:00Z",
        createdBy: null,
        updatedAt: null,
        updatedBy: null,
      }),
    ).toEqual(["Criado em 01/02/2026"]);
  });

  it("adds the last edit with date and author", () => {
    expect(
      describeStaffMemberAudit({
        createdAt: "2026-03-10T13:00:00Z",
        createdBy: ana,
        updatedAt: "2026-12-19T15:30:00Z",
        updatedBy: carla,
      }),
    ).toEqual([
      "Criado em 10/03/2026 por Ana Paula Ferreira",
      "Editado em 19/12/2026 por Carla Mendes",
    ]);
  });
});
