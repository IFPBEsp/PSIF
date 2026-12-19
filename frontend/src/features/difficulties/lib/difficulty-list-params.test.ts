import { describe, expect, it } from "vitest";

import {
  buildActiveDifficultiesUrl,
  buildDifficultyUrl,
  buildInactivateDifficultyUrl,
  buildListDifficultiesUrl,
  buildReactivateDifficultyUrl,
} from "./difficulty-list-params";

describe("difficulty URL builders", () => {
  it("builds list query URL omitting type when TODOS", () => {
    expect(
      buildListDifficultiesUrl({
        page: 1,
        search: " dislexia ",
        type: "TODOS",
        status: "ATIVOS",
      }),
    ).toBe("/difficulties?q=dislexia&status=ATIVOS&page=1&size=20&sort=name%2Casc");
  });

  it("includes type filter when specified", () => {
    expect(
      buildListDifficultiesUrl({
        page: 0,
        search: null,
        type: "DISORDER",
        status: "INATIVOS",
      }),
    ).toBe("/difficulties?type=DISORDER&status=INATIVOS&page=0&size=20&sort=name%2Casc");
  });

  it("builds resource and action URLs", () => {
    const id = "70000000-0000-0000-0000-000000000001";
    expect(buildActiveDifficultiesUrl()).toBe("/difficulties/active");
    expect(buildDifficultyUrl(id)).toBe(`/difficulties/${id}`);
    expect(buildInactivateDifficultyUrl(id)).toBe(`/difficulties/${id}/inactivate`);
    expect(buildReactivateDifficultyUrl(id)).toBe(`/difficulties/${id}/reactivate`);
  });
});
