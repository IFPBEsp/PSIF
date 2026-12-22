import { describe, expect, it } from "vitest";

import {
  DEFAULT_DIFFICULTY_STATUS_FILTER,
  DEFAULT_DIFFICULTY_TYPE_FILTER,
  difficultyStatusFilterLabel,
  difficultyTypeFilterLabel,
} from "./difficulty-filters";

describe("difficulty filters", () => {
  it("uses Ativas and Todos as defaults", () => {
    expect(DEFAULT_DIFFICULTY_STATUS_FILTER).toBe("ATIVOS");
    expect(DEFAULT_DIFFICULTY_TYPE_FILTER).toBe("TODOS");
  });

  it("returns Portuguese labels for status and type filters", () => {
    expect(difficultyStatusFilterLabel("ATIVOS")).toBe("Ativas");
    expect(difficultyStatusFilterLabel("INATIVOS")).toBe("Inativas");
    expect(difficultyStatusFilterLabel("TODOS")).toBe("Todas");

    expect(difficultyTypeFilterLabel("TODOS")).toBe("Todos");
    expect(difficultyTypeFilterLabel("DISABILITY")).toBe("Deficiência");
    expect(difficultyTypeFilterLabel("DISORDER")).toBe("Transtorno");
    expect(difficultyTypeFilterLabel("LEARNING_DIFFICULTY")).toBe("Dificuldade de aprendizagem");
    expect(difficultyTypeFilterLabel("OTHER")).toBe("Outro");
  });
});
