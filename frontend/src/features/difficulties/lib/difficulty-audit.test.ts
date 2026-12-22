import { describe, expect, it } from "vitest";

import { buildDifficultyAuditSummary } from "./difficulty-audit";

describe("buildDifficultyAuditSummary", () => {
  it("formats creation date and actor when never edited", () => {
    expect(
      buildDifficultyAuditSummary({
        createdAt: "2026-12-01T15:00:00Z",
        createdBy: { id: "u1", name: "Ana Paula Ferreira" },
        updatedAt: null,
        updatedBy: null,
      }),
    ).toEqual({
      created: "Criado em 01/12/2026 por Ana Paula Ferreira.",
      updated: null,
    });
  });

  it("formats update date and actor when edited", () => {
    expect(
      buildDifficultyAuditSummary({
        createdAt: "2026-12-01T15:00:00Z",
        createdBy: null,
        updatedAt: "2026-12-10T18:00:00Z",
        updatedBy: { id: "u2", name: "Carla Mendes" },
      }),
    ).toEqual({
      created: "Criado em 01/12/2026.",
      updated: "Editado em 10/12/2026 por Carla Mendes.",
    });
  });
});
